package com.twinkle.demo.appservice;

import com.twinkle.common.annotation.BizModel;
import com.twinkle.activiti.appservice.AbstractWorkflowService;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 申请业务只实现状态钩子，不复制引擎审批/驳回编排。 */
@Service
@BizModel("biz_application")
@RequiredArgsConstructor
public class ApplicationWorkflowAppService extends AbstractWorkflowService {
  private final ApplicationAppService applications;

  /**
   * 审批后按引擎是否结束同步业务状态。
   * @param dto 审批请求
   */
  @Override
  protected void doBizAfterApproval(ApprovalInfo2DTO dto) { applications.approvalResult(dto, false); }

  /**
   * 驳回申请节点时恢复可编辑状态，其余目标仍为审批中。
   * @param dto 已校验并解析目标节点的请求
   */
  @Override
  protected void doBizRollback(ApprovalInfo2DTO dto) { applications.approvalResult(dto, true); }

  /**
   * 作废后同步业务状态。
   * @param dto 作废请求
   */
  @Override
  protected void doBizInvalid(ApprovalInfo2DTO dto) { applications.invalidate(dto.getBizId()); }
}
