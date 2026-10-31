package com.twinkle.bizexample.appservice;

import com.twinkle.activiti.appservice.WorkflowEntryAppService;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.bizexample.domain.assembler.BizExampleAssembler;
import com.twinkle.bizexample.domain.dto.BizExampleApprovalDTO;
import com.twinkle.bizexample.domain.vo.BizExampleApprovalVO;
import com.twinkle.common.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 供应商页面的流程入口，推进仍委托统一Entry与业务钩子。 */
@Service
@RequiredArgsConstructor
public class BizExampleApprovalAppService {
  private final BizExampleAppService bizExamples;
  private final WorkflowEntryAppService workflows;

  /**
   * @param id 供应商ID @return 同业务读范围的真实流程或草稿空快照
   */
  @Transactional(readOnly = true)
  public BizExampleApprovalVO read(Long id) {
    var entity = bizExamples.requireReadable(id);
    if ("draft".equals(entity.getApprovalStatus())) return BizExampleAssembler.emptyApproval();
    var tasks = workflows.tasks(BizExampleAppService.BIZ_MODEL, id);
    String taskId =
        "in_review".equals(entity.getApprovalStatus())
                && SecurityUtils.hasPermi("bizExample:approve")
            ? tasks.stream()
                .filter(
                    task ->
                        "pending".equals(task.getStatus())
                            && SecurityUtils.getUsername().equals(task.getAssignee())
                            && !ProcessConstants.TASK_APPLY_NODE.equals(task.getNodeId()))
                .map(task -> task.getTaskId())
                .findFirst()
                .orElse(null)
            : null;
    return BizExampleAssembler.approval(
        workflows.progress(BizExampleAppService.BIZ_MODEL, id),
        workflows.records(BizExampleAppService.BIZ_MODEL, id),
        tasks,
        taskId);
  }

  /**
   * @param id 路由固定的业务ID @param dto 办理白名单
   */
  @Transactional(rollbackFor = Exception.class)
  public void approve(Long id, BizExampleApprovalDTO dto) {
    ApprovalInfo2DTO request = BizExampleAssembler.approvalRequest(id, dto);
    workflows.approval(request);
  }
}
