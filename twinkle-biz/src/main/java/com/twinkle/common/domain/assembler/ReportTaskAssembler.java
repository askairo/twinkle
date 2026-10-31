package com.twinkle.common.domain.assembler;

import com.github.pagehelper.Page;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.ReportTaskFilter;
import com.twinkle.common.domain.VO.ReportTaskVO;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/** 报表任务与边界视图的纯白名单转换。 */
public final class ReportTaskAssembler {
  /** 启动收口写入的固定失败说明；视图据此区分普通导出失败，不含 SQL/凭据/堆栈。 */
  public static final String INTERRUPTED_CLOSE_MESSAGE = "上次进程异常退出，任务已自动结束；请重新导出。";

  /** 禁止实例化。 */
  private ReportTaskAssembler() {}

  /**
   * @param name 报表名称
   * @param model 业务模型
   * @param actor 已认证创建人
   * @return 带服务器审计和独立流水号的待执行任务
   */
  public static ReportTask task(String name, String model, LoginUser actor) {
    var task = new ReportTask();
    var now = new Date();
    task.setReportNum("EXP-" + UUID.randomUUID().toString().replace("-", ""));
    task.setReportName(name);
    task.setBizModel(model);
    task.setStatus("WAITING");
    task.setFileType("xlsx");
    task.setCreateId(actor.getUserId());
    task.setCreateBy(actor.getUsername());
    task.setCreateName(actor.getUser().getNickName());
    task.setCreateTime(now);
    task.setUpdateId(actor.getUserId());
    task.setUpdateBy(actor.getUsername());
    task.setUpdateName(actor.getUser().getNickName());
    task.setUpdateTime(now);
    task.setIsDel(0);
    return task;
  }

  /**
   * @param query 已校验查询
   * @param ownerId 服务端认证ID
   * @return 不允许客户端覆盖的同归属过滤
   */
  public static ReportTaskFilter filter(ReportTaskQueryDTO query, Long ownerId) {
    var filter = new ReportTaskFilter();
    filter.setOwnerId(ownerId);
    filter.setFileName(query.getFileName() == null ? null : query.getFileName().trim());
    filter.setStatuses(query.getStatus() == null ? List.of() : List.copyOf(query.getStatus()));
    filter.setBeginTime(query.getBeginTime());
    filter.setEndTime(query.getEndTime());
    return filter;
  }

  /**
   * @param task 持久化任务
   * @return 不暴露文件ID/签名的本人视图
   */
  public static ReportTaskVO view(ReportTask task) {
    var view = new ReportTaskVO();
    view.setId(task.getId().toString());
    view.setReportNum(task.getReportNum());
    view.setReportName(task.getReportName());
    view.setBizModel(task.getBizModel());
    view.setStatus(task.getStatus());
    view.setFileName(task.getFileName());
    view.setFileType(task.getFileType());
    view.setTc(task.getTc());
    view.setCreateTime(task.getCreateTime());
    view.setCreateName(task.getCreateName());
    if ("FAIL".equals(task.getStatus()))
      view.setFailureMessage(
          INTERRUPTED_CLOSE_MESSAGE.equals(task.getRemark())
              ? INTERRUPTED_CLOSE_MESSAGE
              : "导出失败，请缩小筛选后重新导出；持续失败请联系管理员。");
    return view;
  }

  /**
   * @param source 本人的真实分页实体
   * @return 保留数据库total的视图列表
   */
  public static List<ReportTaskVO> views(List<ReportTask> source) {
    var values = source.stream().map(ReportTaskAssembler::view).toList();
    if (source instanceof Page<?> original) {
      var page = new Page<ReportTaskVO>(original.getPageNum(), original.getPageSize());
      page.setTotal(original.getTotal());
      page.addAll(values);
      return page;
    }
    return values;
  }
}
