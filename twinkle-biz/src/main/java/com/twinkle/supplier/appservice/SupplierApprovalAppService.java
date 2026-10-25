package com.twinkle.supplier.appservice;

import com.twinkle.activiti.appservice.WorkflowEntryAppService;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.supplier.domain.assembler.SupplierAssembler;
import com.twinkle.supplier.domain.dto.SupplierApprovalDTO;
import com.twinkle.supplier.domain.vo.SupplierApprovalVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 供应商页面的流程入口，推进仍委托统一Entry与业务钩子。 */
@Service
@RequiredArgsConstructor
public class SupplierApprovalAppService {
  private final SupplierAppService suppliers;
  private final WorkflowEntryAppService workflows;

  /** @param id 供应商ID @return 同业务读范围的真实流程或草稿空快照 */
  @Transactional(readOnly=true)
  public SupplierApprovalVO read(Long id) {
    var entity=suppliers.requireReadable(id);
    if("draft".equals(entity.getApprovalStatus())) return SupplierAssembler.emptyApproval();
    var tasks=workflows.tasks(SupplierAppService.BIZ_MODEL,id);
    String taskId="in_review".equals(entity.getApprovalStatus()) && SecurityUtils.hasPermi("supplier:approve")
        ? tasks.stream().filter(task -> "pending".equals(task.getStatus()) && SecurityUtils.getUsername().equals(task.getAssignee())
            && !ProcessConstants.TASK_APPLY_NODE.equals(task.getNodeId())).map(task -> task.getTaskId()).findFirst().orElse(null) : null;
    return SupplierAssembler.approval(workflows.progress(SupplierAppService.BIZ_MODEL,id),
        workflows.records(SupplierAppService.BIZ_MODEL,id),tasks,taskId);
  }

  /** @param id 路由固定的业务ID @param dto 办理白名单 */
  @Transactional(rollbackFor=Exception.class)
  public void approve(Long id,SupplierApprovalDTO dto) {
    ApprovalInfo2DTO request=SupplierAssembler.approvalRequest(id,dto);
    workflows.approval(request);
  }
}
