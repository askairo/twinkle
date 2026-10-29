package com.twinkle.demo.appservice;

import com.twinkle.common.annotation.BizModel;
import com.twinkle.activiti.appservice.AbstractWorkflowService;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 申请业务只实现状态钩子，不复制引擎审批/驳回编排。 */
@Service
@BizModel("biz_application")
@RequiredArgsConstructor
public class ApplicationWorkflowAppService extends AbstractWorkflowService {
  private final ApplicationAppService applications;
  private final TodoRemindAppService todoRemind;

  /**
   * 审批后按引擎是否结束同步业务状态，并可选触发待办提醒 sync（受开关控制）。
   * @param dto 审批请求
   */
  @Override
  protected void doBizAfterApproval(ApprovalInfo2DTO dto) {
    applications.approvalResult(dto, false);
    todoRemind.syncAfterWorkflow(ApplicationAppService.BIZ_MODEL, dto.getBizId());
  }

  /**
   * 驳回申请节点时恢复可编辑状态，其余目标仍为审批中。提醒 sync 在引擎状态变更后执行。
   * @param dto 已校验并解析目标节点的请求
   */
  @Override
  protected void doBizRollback(ApprovalInfo2DTO dto) {
    applications.approvalResult(dto, true);
  }

  /**
   * 引擎驳回完成后同步提醒项（关闭旧审批人 pending，按新 active task 建项）。
   * @param dto 已完成引擎驳回的请求
   */
  @Override
  protected void doBizAfterRollback(ApprovalInfo2DTO dto) {
    todoRemind.syncAfterWorkflow(ApplicationAppService.BIZ_MODEL, dto.getBizId());
  }

  /**
   * 作废后同步业务状态并关闭提醒项。
   * @param dto 作废请求
   */
  @Override
  protected void doBizInvalid(ApprovalInfo2DTO dto) {
    applications.invalidate(dto.getBizId());
    todoRemind.syncAfterWorkflow(ApplicationAppService.BIZ_MODEL, dto.getBizId());
  }
}
