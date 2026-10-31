package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO;
import com.twinkle.activiti.domain.vo.ApprovalProgressVO;
import com.twinkle.activiti.domain.vo.ApprovalRecordGroupVO;
import com.twinkle.activiti.utils.RollbackTargets;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 统一审批接口边界，在业务钩子之前完成权限与跳转目标验证。 */
@Service
@RequiredArgsConstructor
public class WorkflowEntryAppService {
  private final WorkflowAccessAppService access;
  private final IProcessQueryAppService queries;
  private final WorkflowServiceFactory factory;
  private final com.twinkle.activiti.service.IWorkflowService workflows;
  private final com.twinkle.activiti.service.MultiApprovalService multi;

  /**
   * 查询授权流程进度。
   *
   * @param model 业务模型
   * @param id 业务 ID
   * @return 审批进度
   */
  public List<ApprovalProgressVO> progress(String model, Long id) {
    String processId = access.requireReadable(model, id).getProcInstId();
    var progress = queries.selectApprovalProgressList(processId);
    com.twinkle.activiti.domain.assembler.ApprovalTaskAssembler.enrich(
        progress,
        com.twinkle.activiti.domain.assembler.ApprovalTaskAssembler.toVOs(
            multi.history(processId), multi.comments(processId)));
    return progress;
  }

  /**
   * 查询授权历史记录。
   *
   * @param model 业务模型
   * @param id 业务 ID
   * @return 分组审批历史
   */
  public List<ApprovalRecordGroupVO> records(String model, Long id) {
    String processId = access.requireReadable(model, id).getProcInstId();
    var records = queries.selectApprovedRecords(processId);
    var participants =
        com.twinkle.activiti.domain.assembler.ApprovalTaskAssembler.toVOs(
            multi.history(processId), multi.comments(processId));
    com.twinkle.activiti.domain.assembler.ApprovalTaskAssembler.enrichRecords(
        records, participants);
    return records;
  }

  /**
   * @param model business model @param id business id @return every actual task/person/round,
   *     guarded by process visibility
   */
  public java.util.List<com.twinkle.activiti.domain.vo.ApprovalTaskVO> tasks(
      String model, Long id) {
    String processId = access.requireReadable(model, id).getProcInstId();
    return com.twinkle.activiti.domain.assembler.ApprovalTaskAssembler.toVOs(
        multi.history(processId), multi.comments(processId));
  }

  /**
   * 返回当前办理人可选择的历史前置节点。
   *
   * @param model 业务模型
   * @param id 业务 ID
   * @return 最近节点优先的目标集合
   */
  public List<String> rollbackTargets(String model, Long id) {
    var task = access.requireTask(model, id);
    return RollbackTargets.find(task.getProcessInstanceId(), task);
  }

  /**
   * 校验请求和历史目标后再执行具体业务钩子及流程操作。
   *
   * @param dto 审批请求
   */
  @Transactional(rollbackFor = Exception.class)
  public void approval(ApprovalInfo2DTO dto) {
    if (workflows.lockApproval(dto.getBizModel(), dto.getBizId()) == null)
      throw new ServiceException("流程不存在，请刷新。");
    var workflow = access.requireReadable(dto.getBizModel(), dto.getBizId());
    dto.setBizModel(workflow.getBizModel());
    var task = access.requireTask(dto.getBizModel(), dto.getBizId(), dto.getTaskId());
    multi.snapshot(task.getProcessInstanceId());
    if (multi.isMulti(task) && (dto.getTaskId() == null || dto.getTaskId().isBlank()))
      throw new ServiceException("多人审批必须指定当前任务ID，请刷新待办后重试。", 409);
    if (!List.of(0, 1).contains(dto.getState())) throw new ServiceException("请选择通过或驳回。");
    if (dto.getState() == 0) {
      List<String> targets = RollbackTargets.find(task.getProcessInstanceId(), task);
      if (targets.isEmpty()) throw new ServiceException("当前没有可驳回的历史节点。");
      if (dto.getToTaskDefinitionKey() == null || dto.getToTaskDefinitionKey().isBlank()) {
        String configured = factory.getService(dto.getBizModel()).defaultRollbackTarget();
        dto.setToTaskDefinitionKey(configured == null ? targets.get(0) : configured);
      }
      if (!targets.contains(dto.getToTaskDefinitionKey()))
        throw new ServiceException("请选择当前流程已办理的前置节点。");
    }
    // HTTP办理默认不接受任意引擎变量；受信业务数据应由服务端钩子提供，不能只保护示例模型。
    dto.setVariables(Map.of());
    factory.getService(dto.getBizModel()).approval(dto);
  }

  /**
   * 仅申请人或管理员可作废其流程。
   *
   * @param dto 作废请求
   */
  @Transactional(rollbackFor = Exception.class)
  public void invalid(ApprovalInfo2DTO dto) {
    workflows.lockApproval(dto.getBizModel(), dto.getBizId());
    Workflow workflow = access.requireReadable(dto.getBizModel(), dto.getBizId());
    if (!SecurityUtils.isAdmin(SecurityUtils.getUserId())
        && !SecurityUtils.getUserId().equals(workflow.getApplicantId())) {
      throw new ServiceException("只有申请人可作废该流程。");
    }
    dto.setBizModel(workflow.getBizModel());
    factory.getService(dto.getBizModel()).invalid(dto);
  }

  /**
   * 流程参与人补充历史说明。
   *
   * @param dto 记录内容
   */
  @Transactional(rollbackFor = Exception.class)
  public void supplement(WorkflowApprovalRecordDTO dto) {
    Workflow workflow = access.requireReadable(dto.getBizModel(), dto.getBizId());
    dto.setBizModel(workflow.getBizModel());
    factory.getService(dto.getBizModel()).supplement(dto);
  }
}
