package com.twinkle.example.appservice;

import com.twinkle.activiti.appservice.AbstractWorkflowService;
import com.twinkle.activiti.appservice.WorkflowReadPolicy;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.common.annotation.BizModel;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 只提供供应商业务钩子与流程读范围，不复制流程推进/记录/驳回实现。 */
@Service
@BizModel("biz_example")
@RequiredArgsConstructor
public class ExampleWorkflowAppService extends AbstractWorkflowService
    implements WorkflowReadPolicy {
  private final ExampleAppService examples;
  private final ExampleQueryAppService queries;
  private final TodoRemindAppService todoRemind;

  /**
   * @return 本策略业务模型
   */
  @Override
  public String model() {
    return ExampleQueryAppService.BIZ_MODEL;
  }

  /**
   * @param businessId 主键 @return 当前用户是否拥有业务读取权限
   */
  @Override
  public boolean canRead(Long businessId) {
    try {
      queries.requireReadable(businessId);
      return true;
    } catch (ServiceException denied) {
      return false;
    }
  }

  /**
   * @return 供应商首版统一退回申请人
   */
  @Override
  public String defaultRollbackTarget() {
    return ProcessConstants.TASK_APPLY_NODE;
  }

  /**
   * @param dto 待推进请求
   */
  @Override
  protected void doBizBeforeApproval(ApprovalInfo2DTO dto) {
    examples.requireApprovable(dto);
  }

  /**
   * @param dto 已推进请求
   */
  @Override
  protected void doBizAfterApproval(ApprovalInfo2DTO dto) {
    examples.approvalResult(dto, false);
    todoRemind.syncAfterWorkflow("biz_example", dto.getBizId());
  }

  /**
   * @param dto 待驳回请求；业务校验与状态在引擎驳回前完成
   */
  @Override
  protected void doBizRollback(ApprovalInfo2DTO dto) {
    examples.requireApprovable(dto);
    examples.approvalResult(dto, true);
  }

  /**
   * @param dto 引擎已驳回；再 sync 新目标 assignee 提醒
   */
  @Override
  protected void doBizAfterRollback(ApprovalInfo2DTO dto) {
    todoRemind.syncAfterWorkflow("biz_example", dto.getBizId());
  }

  /**
   * @param dto 补充记录请求；共享读取权限不授予历史写入权限
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public void supplement(com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO dto) {
    throw new ServiceException("供应商首版不开放补充审批记录，查看权限不授予历史写入权限。", 403);
  }

  /**
   * @param dto 作废请求；本业务当前不开放作废，也不能由通用HTTP旁路
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public void invalid(ApprovalInfo2DTO dto) {
    throw new ServiceException("供应商首版不支持作废或已审批变更，请保留准入历史。");
  }
}
