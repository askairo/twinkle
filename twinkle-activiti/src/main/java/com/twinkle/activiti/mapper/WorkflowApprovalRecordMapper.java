package com.twinkle.activiti.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.activiti.domain.WorkflowApprovalRecord;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordQueryDTO;
import com.twinkle.activiti.domain.vo.WorkflowApprovalRecordVO;
import java.util.List;

/**
 * 流程审批记录Mapper接口
 *
 * @author twinkle
 * @date 2026-10-26
 */
public interface WorkflowApprovalRecordMapper extends BaseMapper<WorkflowApprovalRecord> {

  /**
   * 查询流程审批记录列表
   *
   * @param workflowApprovalRecordQueryDTO 查询入参
   * @return 流程审批记录集合
   */
  public List<WorkflowApprovalRecordVO> selectWorkflowApprovalRecordVOList(
      WorkflowApprovalRecordQueryDTO workflowApprovalRecordQueryDTO);

  /**
   * 查询流程审批记录审批列表
   *
   * @param workflowApprovalRecordQueryDTO 查询入参
   * @return 流程审批记录集合
   */
  public List<WorkflowApprovalRecordVO> selectWorkflowApprovalRecordVOProcessList(
      WorkflowApprovalRecordQueryDTO workflowApprovalRecordQueryDTO);

  /**
   * 批量修改流程审批记录
   *
   * @param workflowApprovalRecords 流程审批记录
   * @return 结果
   */
  public int batchUpdateWorkflowApprovalRecord(
      List<WorkflowApprovalRecord> workflowApprovalRecords);
}
