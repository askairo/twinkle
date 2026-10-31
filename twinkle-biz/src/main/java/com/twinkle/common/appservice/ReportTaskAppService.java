package com.twinkle.common.appservice;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.ListProcessService;
import com.twinkle.common.core.ListQueryService;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.assembler.ReportTaskAssembler;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.service.IReportTaskService;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** 通用异步报表工具：创建任务、携带身份执行、私有上传、成功/失败闭环。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportTaskAppService {
  public static final int MAX_ROWS = 100_000;
  private static final Object[] SUBMISSION_LOCKS = new Object[64];

  static {
    for (int i = 0; i < SUBMISSION_LOCKS.length; i++) SUBMISSION_LOCKS[i] = new Object();
  }

  private final IReportTaskService reportTaskService;
  private final EasyExcelAppService easyExcelAppService;

  /**
   * @param reportName 报表名称
   * @param bizModel 业务模型
   * @param list 调用者已冻结的数据
   * @param fetcher 同模块的纯转换
   * @param clazz 显式Excel列模型
   * @return 待执行任务ID
   */
  public <T, V> Long export(
      String reportName,
      String bizModel,
      List<T> list,
      ListProcessService<T, V> fetcher,
      Class<V> clazz) {
    List<T> snapshot = List.copyOf(list);
    if (snapshot.size() > MAX_ROWS) throw new ServiceException("导出最多10万条，请缩小筛选。", 400);
    return submit(
        reportName,
        bizModel,
        name -> easyExcelAppService.exportAndUploadToOss(name, fetcher.process(snapshot), clazz));
  }

  /**
   * @param reportName 报表名称
   * @param bizModel 业务模型
   * @param queryParam 调用者冻结的查询
   * @param fetcher 每次按当前用户范围查询
   * @param clazz 显式Excel列模型
   * @return 任务ID；查询结果超限不会截断成功
   */
  public <T, V> Long export(
      String reportName,
      String bizModel,
      T queryParam,
      ListQueryService<T, V> fetcher,
      Class<V> clazz) {
    return submit(
        reportName,
        bizModel,
        name -> {
          PageHelper.startPage(1, MAX_ROWS + 1, false);
          try {
            var rows = fetcher.list(queryParam);
            if (rows.size() > MAX_ROWS)
              throw new IllegalStateException("Export row limit exceeded");
            return easyExcelAppService.exportAndUploadToOss(name, rows, clazz);
          } finally {
            PageHelper.clearPage();
          }
        });
  }

  /**
   * @param reportName 报表名称
   * @param bizModel 业务模型
   * @param select 冻结筛选、每页重新校验当前用户范围的查询
   * @param pageSize 批次大小，1至5000
   * @param clazz 显式Excel列模型
   * @return 任务ID；分页落临时文件后用通用上传，支持私有MinIO
   */
  public <V> Long export(
      String reportName, String bizModel, Supplier<List<V>> select, int pageSize, Class<V> clazz) {
    if (pageSize < 1 || pageSize > 5000) throw new IllegalArgumentException("导出批次必须为1至5000");
    return submit(
        reportName,
        bizModel,
        name -> {
          var written = new AtomicLong();
          Supplier<List<V>> bounded =
              () -> {
                List<V> rows = Objects.requireNonNull(select.get(), "Export query returned null");
                if ((rows instanceof Page<?> page && page.getTotal() > MAX_ROWS)
                    || written.addAndGet(rows.size()) > MAX_ROWS)
                  throw new IllegalStateException("Export row limit exceeded");
                return rows;
              };
          return easyExcelAppService.exportAndUploadToOss(
              name, reportName, bounded, pageSize, clazz);
        });
  }

  /**
   * @param name 安全名称
   * @param model 业务模型
   * @param generate 生成并上传，返回文件ID
   * @return 已落库任务ID
   */
  private Long submit(String name, String model, Function<String, String> generate) {
    var actor = SecurityUtils.requireLoginUser();
    if (name == null
        || name.isBlank()
        || name.length() > 30
        || name.matches(".*[\\\\/:*?\"<>|\\r\\n].*")
        || model == null
        || model.isBlank()
        || model.length() > 200) throw new IllegalArgumentException("报表名称或模型无效");
    ReportTask task;
    synchronized (
        SUBMISSION_LOCKS[Math.floorMod(actor.getUserId().hashCode(), SUBMISSION_LOCKS.length)]) {
      if (reportTaskService.activeCount(actor.getUserId()) >= 3)
        throw new ServiceException("已有3个导出任务处理中，请等待完成后再试。", 429);
      task = ReportTaskAssembler.task(name, model, actor);
      if (!reportTaskService.save(task) || task.getId() == null)
        throw new ServiceException("导出任务未能创建，请稍后重试。");
    }
    Runnable schedule =
        () -> {
          try {
            ContextAwareAsyncExecutor.execute(() -> run(task, generate));
          } catch (RuntimeException rejected) {
            fail(task, 0L, rejected);
          }
        };
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            /** 只在外层事务提交后投递，避免工作线程找不到尚未提交的记录。 */
            @Override
            public void afterCommit() {
              schedule.run();
            }
          });
    } else schedule.run();
    return task.getId();
  }

  /**
   * @param task 已提交的本人任务
   * @param generate 生成上传函数
   */
  private void run(ReportTask task, Function<String, String> generate) {
    long start = System.nanoTime();
    try {
      SecurityUtils.requireLoginUser();
      task.setStatus("RUNNING");
      if (!reportTaskService.transition(task, List.of("WAITING"))) return;
      String name = task.getReportName() + "_" + DateUtils.dateTimeNow() + ".xlsx";
      String fileId = generate.apply(name);
      if (fileId == null || fileId.isBlank()) throw new IllegalStateException("No generated file");
      task.setStatus("SUCCESS");
      task.setFileId(fileId);
      task.setFileName(name);
      task.setTc((System.nanoTime() - start) / 1_000_000);
      task.setRemark(null);
      if (!reportTaskService.transition(task, List.of("RUNNING")))
        log.warn("[report] completion not applied, taskId={}", task.getId());
    } catch (Exception error) {
      fail(task, (System.nanoTime() - start) / 1_000_000, error);
    } finally {
      PageHelper.clearPage();
    }
  }

  /**
   * 应用启动时将残留 WAITING/RUNNING 收成 FAIL；不自动重试、不伪造 SUCCESS。 CAS transition 因状态已变失败则跳过并记日志，避免误杀已完成任务。
   *
   * @return 成功收口的任务数
   */
  public int failInterruptedOnStartup() {
    var stuck = reportTaskService.listStuck();
    int closed = 0;
    for (ReportTask task : stuck) {
      task.setStatus("FAIL");
      task.setFileId(null);
      task.setRemark(ReportTaskAssembler.INTERRUPTED_CLOSE_MESSAGE);
      try {
        if (reportTaskService.transition(task, List.of("WAITING", "RUNNING"))) {
          closed++;
          log.info("[report] interrupted task closed on startup, taskId={}", task.getId());
        } else {
          log.info("[report] interrupted close skipped (state changed), taskId={}", task.getId());
        }
      } catch (Exception persistence) {
        log.warn(
            "[report] interrupted close failed, taskId={}, type={}",
            task.getId(),
            persistence.getClass().getSimpleName());
      }
    }
    if (closed > 0) log.info("[report] interrupted close finished, closed={}", closed);
    return closed;
  }

  /**
   * @param task 已创建任务
   * @param elapsed 耗时毫秒
   * @param error 原因只写类型，不向用户/日志泄露SQL、凭据或签名
   */
  private void fail(ReportTask task, long elapsed, Exception error) {
    task.setStatus("FAIL");
    task.setFileId(null);
    task.setTc(elapsed);
    task.setRemark("导出失败，请缩小筛选后重试。");
    try {
      reportTaskService.transition(task, List.of("WAITING", "RUNNING"));
    } catch (Exception persistence) {
      log.warn(
          "[report] failure persistence unavailable, taskId={}, type={}",
          task.getId(),
          persistence.getClass().getSimpleName());
    }
    log.warn(
        "[report] export failed, taskId={}, type={}",
        task.getId(),
        error.getClass().getSimpleName());
  }
}
