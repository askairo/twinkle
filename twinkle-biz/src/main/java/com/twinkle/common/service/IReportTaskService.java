package com.twinkle.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.ReportTaskFilter;
import java.util.List;

/** 报表任务实体持久化；HTTP、当前用户和转换只在AppService处理。 */
public interface IReportTaskService extends IService<ReportTask> {
  /**
   * @param filter 服务端绑定归属的查询
   * @return 可分页实体
   */
  List<ReportTask> owned(ReportTaskFilter filter);

  /**
   * @param fileId 文件标识
   * @return 所有有效报表关系，用于文件入口不可绕过的归属检查
   */
  List<ReportTask> references(String fileId);

  /**
   * @param task 包含任务ID、归属和终态字段的实体
   * @param expected 允许的原状态
   * @return 是否完成CAS状态更新
   */
  boolean transition(ReportTask task, List<String> expected);

  /**
   * @param ownerId 服务器身份
   * @return 该用户尚未结束的任务数
   */
  long activeCount(Long ownerId);

  /**
   * @return 未删除且仍处于 WAITING/RUNNING 的任务（启动收口扫描用）
   */
  List<ReportTask> listStuck();
}
