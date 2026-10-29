package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.WorkflowApprovalRecord;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO;
import com.twinkle.common.core.domain.dto.CommonTagDTO;
import com.twinkle.common.enums.BizTagEnum;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.enums.YesNoState;
import com.twinkle.common.server.CommonTagService;
import com.twinkle.common.utils.AutoFillUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/**
 * 描述: WorkflowService的通用实现
 *
 * <p>通过@BizModel，来执行各自特殊的业务逻辑。
 *
 * <p>批量通过/驳回不在此循环：走紧邻的 {@link WorkflowBatchApprovalAppService}，
 * 逐条独立事务后再进入 {@link #approval(ApprovalInfo2DTO)}，业务只调通用 HTTP/API。
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public abstract class AbstractWorkflowService implements WorkflowService {
  @Autowired private WorkflowAppService workflowAppService;
  @Autowired private IProcessAppService processAppService;
  @Autowired private CommonTagService commonTagService;
  @Autowired private WorkflowAccessAppService workflowAccess;
  @Autowired private com.twinkle.activiti.service.MultiApprovalService multiApproval;

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void approval(ApprovalInfo2DTO dto) {
    AutoFillUtil.autoFill(dto, BusinessType.APPROVE);
    if (dto.getState() == YesNoState.YES.getCode()) {
      boolean completesNode = multiApproval.willAdvance(workflowAccess.requireTask(dto.getBizModel(), dto.getBizId(), dto.getTaskId()));
      if (completesNode) doBizBeforeApproval(dto);
      processAppService.approval(dto);
      if (completesNode) doBizAfterApproval(dto);
    } else {
      doBizRollback(dto);
      processAppService.rollback(dto);
      doBizAfterRollback(dto);
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void invalid(ApprovalInfo2DTO dto) {
    processAppService.invalid(dto);

    doBizInvalid(dto);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void supplement(WorkflowApprovalRecordDTO dto) {
    long recordId =workflowAppService.supplement(dto);

    // 打"补"标签
    commonTagService.save(
            CommonTagDTO.builder()
                        .bizId(recordId)
                        .bizModel(WorkflowApprovalRecord.BIZ_MODEL)
                        .tag(BizTagEnum.SUPPLEMENT.getCode())
                        .remark("补充审批")
                        .build());

    doBizSupplement(dto);
  }

  /** 默认空实现，可被子类重写 */
  protected void doBizSupplement(WorkflowApprovalRecordDTO dto) {}

  /** 默认空实现，可被子类重写 */
  protected void doBizInvalid(ApprovalInfo2DTO dto) {}

  /** 默认空实现，可被子类重写 */
  protected void doBizBeforeApproval(ApprovalInfo2DTO dto) {}

  /** 默认空实现，可被子类重写 */
  protected void doBizAfterApproval(ApprovalInfo2DTO dto) {}

  /** 默认空实现，可被子类重写 */
  protected void doBizRollback(ApprovalInfo2DTO dto) {}

  /** 引擎驳回完成后调用；提醒 sync 等依赖新 active task 的逻辑放这里。 */
  protected void doBizAfterRollback(ApprovalInfo2DTO dto) {}
}

