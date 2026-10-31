package com.twinkle.common.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.ReportTaskFilter;
import com.twinkle.common.mapper.ReportTaskMapper;
import com.twinkle.common.service.IReportTaskService;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 报表持久化，所有查询带明确归属，终态使用CAS且不复活逻辑删除记录。 */
@Service
public class ReportTaskServiceImpl extends ServiceImpl<ReportTaskMapper, ReportTask>
    implements IReportTaskService {
  /**
   * @param filter 已绑定当前用户的持久化过滤
   * @return 真实分页实体，固定按ID倒序
   */
  @Override
  public List<ReportTask> owned(ReportTaskFilter filter) {
    return lambdaQuery()
        .eq(ReportTask::getIsDel, 0)
        .eq(ReportTask::getCreateId, filter.getOwnerId())
        .in(
            filter.getStatuses() != null && !filter.getStatuses().isEmpty(),
            ReportTask::getStatus,
            filter.getStatuses())
        .and(
            filter.getFileName() != null && !filter.getFileName().isBlank(),
            q ->
                q.like(ReportTask::getFileName, filter.getFileName())
                    .or()
                    .like(ReportTask::getReportName, filter.getFileName()))
        .ge(filter.getBeginTime() != null, ReportTask::getCreateTime, filter.getBeginTime())
        .le(filter.getEndTime() != null, ReportTask::getCreateTime, filter.getEndTime())
        .orderByDesc(ReportTask::getId)
        .list();
  }

  /**
   * @param fileId 精确文件标识
   * @return 有效报表引用
   */
  @Override
  public List<ReportTask> references(String fileId) {
    return lambdaQuery().eq(ReportTask::getIsDel, 0).eq(ReportTask::getFileId, fileId).list();
  }

  /**
   * @param ownerId 服务器认证ID
   * @return 本人活动任务数
   */
  @Override
  public long activeCount(Long ownerId) {
    return lambdaQuery()
        .eq(ReportTask::getIsDel, 0)
        .eq(ReportTask::getCreateId, ownerId)
        .in(ReportTask::getStatus, List.of("WAITING", "RUNNING"))
        .count();
  }

  /**
   * @return 未删除且状态仍为 WAITING/RUNNING 的任务
   */
  @Override
  public List<ReportTask> listStuck() {
    return lambdaQuery()
        .eq(ReportTask::getIsDel, 0)
        .in(ReportTask::getStatus, List.of("WAITING", "RUNNING"))
        .list();
  }

  /**
   * @param task 当前任务ID、归属和新状态
   * @param expected 允许的原状态
   * @return CAS是否成功；独立提交以兼容事务提交后调度失败的记录
   */
  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
  public boolean transition(ReportTask task, List<String> expected) {
    return lambdaUpdate()
        .eq(ReportTask::getId, task.getId())
        .eq(ReportTask::getCreateId, task.getCreateId())
        .eq(ReportTask::getIsDel, 0)
        .in(ReportTask::getStatus, expected)
        .set(ReportTask::getStatus, task.getStatus())
        .set(ReportTask::getFileId, task.getFileId())
        .set(ReportTask::getFileName, task.getFileName())
        .set(ReportTask::getFileType, task.getFileType())
        .set(ReportTask::getTc, task.getTc())
        .set(ReportTask::getRemark, task.getRemark())
        .set(ReportTask::getUpdateId, task.getCreateId())
        .set(ReportTask::getUpdateBy, task.getCreateBy())
        .set(ReportTask::getUpdateName, task.getCreateName())
        .set(ReportTask::getUpdateTime, new Date())
        .update();
  }
}
