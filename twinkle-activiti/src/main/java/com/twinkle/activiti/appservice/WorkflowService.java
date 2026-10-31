package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO;

/**
 * 描述: 定义流程相关接口，用于WorkflowController统一调用
 *
 * <p>通过bizModel区分不同业务模块
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface WorkflowService {

  /**
   * @return 业务指定的默认退回节点；null沿用最近历史前置节点
   */
  default String defaultRollbackTarget() {
    return null;
  }

  /**
   * 审批
   *
   * @param approvalInfo2DTO 审批入参
   */
  public void approval(ApprovalInfo2DTO approvalInfo2DTO);

  /**
   * 作废
   *
   * @param approvalInfo2DTO 作废入参
   */
  public void invalid(ApprovalInfo2DTO approvalInfo2DTO);

  /**
   * 补充审批记录
   *
   * @param approvalRecordDTO 补充审批记录入参
   */
  public void supplement(WorkflowApprovalRecordDTO approvalRecordDTO);
}
