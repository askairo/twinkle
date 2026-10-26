package com.twinkle.common.appservice;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.ListProcessService;
import com.twinkle.common.core.ListQueryService;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.service.IReportTaskService;
import com.twinkle.common.utils.AutoFillUtil;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import com.twinkle.system.service.ISysCodeService;
import java.util.List;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ReportTaskAppService {
  @Autowired private IReportTaskService reportTaskService;
  @Autowired private ISysCodeService sysCodeService;
  @Autowired private EasyExcelAppService easyExcelAppService;

  /**
   * 导出（处理列表）
   *
   * <p>ListProcessService表示对列表数据进行数据处理，输入是列表
   *
   * @param reportName 报表名称
   * @param bizModel 业务模型
   * @param list 原列表
   * @param fetcher 数据获取
   * @param clazz 数据类型
   * @return 导出任务ID
   */
  public <T, V> Long export(
      String reportName,
      String bizModel,
      List<T> list,
      ListProcessService<T, V> fetcher,
      Class<V> clazz) {

    // 生成报表记录
    long id = addReportTask(reportName, bizModel);

    // 异步执行导出，更新报表记录
    ContextAwareAsyncExecutor.execute(() -> doExport(reportName, list, fetcher, clazz, id));

    return id;
  }

  private <T, V> void doExport(
      String reportName, List<T> list, ListProcessService<T, V> fetcher, Class<V> clazz, Long id) {

    long startTime = System.currentTimeMillis();
    String fileName = String.format("%s_%s.xlsx", reportName, DateUtils.dateTimeNow());

    String fileId =
        easyExcelAppService.exportAndUploadToOss(fileName, fetcher.process(list), clazz);

    // 更新导出任务
    updateReportTask(id, fileId, fileName, startTime);
  }

  /**
   * 导出（不分页）
   *
   * @param reportName 报表名称
   * @param bizModel 业务模型
   * @param queryParam 查询参数
   * @param fetcher 数据获取
   * @param clazz 数据类型
   * @return 导出任务ID
   */
  public <T, V> Long export(
      String reportName,
      String bizModel,
      T queryParam,
      ListQueryService<T, V> fetcher,
      Class<V> clazz) {

    // 生成报表记录
    long id = addReportTask(reportName, bizModel);

    // 异步执行导出，更新报表记录
    ContextAwareAsyncExecutor.execute(() -> doExport(reportName, queryParam, fetcher, clazz, id));

    return id;
  }

  private <T, V> void doExport(
      String reportName, T queryParam, ListQueryService<T, V> fetcher, Class<V> clazz, Long id) {

    long startTime = System.currentTimeMillis();
    String fileName = String.format("%s_%s.xlsx", reportName, DateUtils.dateTimeNow());

    PageHelper.startPage(1, 100000);
    String fileId =
        easyExcelAppService.exportAndUploadToOss(fileName, fetcher.list(queryParam), clazz);

    // 更新导出任务
    updateReportTask(id, fileId, fileName, startTime);
  }

  /**
   * 导出（分页抓取）
   *
   * <p>由 {@link com.twinkle.common.utils.PageHelperUtils#paginate} 驱动分页， 每页数据以 EasyExcel SAX 模式写入
   * PipedOutputStream，主线程并发上传， 内存中同时仅保留一页数据，适用于大批量导出场景。
   *
   * @param select 查询 lambda（例：() -> queryAppService.exportList(param)）
   * @param pageSize 每页数据量
   * @param clazz 数据类型
   * @return 导出任务ID
   */
  public <V> Long export(
      String reportName, String bizModel, Supplier<List<V>> select, int pageSize, Class<V> clazz) {

    long id = addReportTask(reportName, bizModel);
    ContextAwareAsyncExecutor.execute(() -> doExport(reportName, select, pageSize, clazz, id));
    return id;
  }

  private <V> void doExport(
      String reportName, Supplier<List<V>> select, int pageSize, Class<V> clazz, Long id) {

    long startTime = System.currentTimeMillis();
    String fileName = String.format("%s_%s.xlsx", reportName, DateUtils.dateTimeNow());
    String sheetName = StrUtil.subBefore(fileName, "_", true);

    // 执行导出和上传任务
    String fileId =
        easyExcelAppService.exportAndUploadToOssStreaming(
            fileName, sheetName, select, pageSize, clazz);

    updateReportTask(id, fileId, fileName, startTime);
  }

  private Long addReportTask(String reportName, String bizModel) {
    ReportTask reportTask = new ReportTask();
    reportTask.setReportNum(sysCodeService.generateCode(ReportTask.BIZ_MODEL));
    reportTask.setReportName(reportName);
    reportTask.setBizModel(bizModel);
    AutoFillUtil.autoFill(reportTask, BusinessType.INSERT);
    reportTaskService.save(reportTask);
    return reportTask.getId();
  }

  private void updateReportTask(long id, String fileId, String fileName, long startTime) {
    ReportTask reportTask = new ReportTask();
    reportTask.setId(id);
    reportTask.setStatus(StrUtil.isEmpty(fileId) ? "FAIL" : "SUCCESS");
    reportTask.setFileId(fileId);
    reportTask.setFileName(fileName);
    reportTask.setFileType("xlsx");
    reportTask.setTc(System.currentTimeMillis() - startTime);
    reportTaskService.updateById(reportTask);
  }
}

