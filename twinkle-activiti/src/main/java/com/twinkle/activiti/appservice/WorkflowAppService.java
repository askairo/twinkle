package com.twinkle.activiti.appservice;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.UUID;
import com.twinkle.activiti.constants.ProcessStatus;
import com.twinkle.activiti.domain.ActHiAttachment;
import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.domain.WorkflowApprovalRecord;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.AttachmentDTO;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO;
import com.twinkle.activiti.service.IActHiAttachmentService;
import com.twinkle.activiti.service.IWorkflowApprovalRecordService;
import com.twinkle.activiti.service.IWorkflowService;
import com.twinkle.common.utils.SecurityUtils;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkflowAppService {
  @Autowired private IWorkflowService workflowService;
  @Autowired private IWorkflowApprovalRecordService workflowApprovalRecordService;
  @Autowired private IActHiAttachmentService attachmentService;
  public Integer invalidWorkflow(ApprovalInfo2DTO approvalInfo2DTO) {
    // 增加作废记录
    supplement(approvalInfo2DTO.toInvalidRecordDTO());
    // 修改业务数据
    invalidWorkflow(approvalInfo2DTO.getBizModel(), approvalInfo2DTO.getBizId());
    return 1;
  }

  private void invalidWorkflow(String bizModel, Long bizId) {
    Workflow workflow = workflowService.getOne(bizModel, bizId);
    // 修改业务数据状态
    workflow.setWorkflowStatus(ProcessStatus.INVALID.getCode());
    // 设置待审批人
    workflow.setCurrentNodeKey("");
    workflow.setCurrentNodeName("");
    workflow.setApproverName("");
    workflow.setApproverBy("");
    workflow.setApproverId("");

    // 设置作废人信息
    workflow.setInvalidId(SecurityUtils.getUserId());
    workflow.setInvalidBy(SecurityUtils.getUsername());
    workflow.setInvalidName(SecurityUtils.getNickName());
    workflow.setInvalidTime(LocalDateTime.now());
    workflowService.updateById(workflow);
  }

  @Transactional()
  public Long supplement(WorkflowApprovalRecordDTO approvalRecordDTO) {
    Workflow workflow = checkWorkflow(approvalRecordDTO);
    String taskId = UUID.fastUUID().toString();
    WorkflowApprovalRecord record = approvalRecordDTO.toEntity();
    record.setTaskId(taskId);
    record.setProcInstId(workflow.getProcInstId());
    record.setApprover(SecurityUtils.getUsername());
    workflowApprovalRecordService.save(record);
    saveAttachments(workflow.getProcInstId(), taskId, approvalRecordDTO.getAttachments());

    return record.getId();
  }

  private Workflow checkWorkflow(WorkflowApprovalRecordDTO approvalRecordDTO) {
    Workflow workflow = workflowService.getOne(approvalRecordDTO.getBizModel(), approvalRecordDTO.getBizId());
    Assert.notNull(workflow, "找不到流程信息，请确认是否发起流程。");
    return workflow;
  }

  /**
   * 保存附件到流程附件表
   *
   * @param processInstanceId 流程实例ID
   * @param taskId 任务ID
   * @param attachments 附件
   */
  private void saveAttachments(String processInstanceId, String taskId, List<AttachmentDTO> attachments) {
    if(CollectionUtil.isEmpty(attachments)){
      return;
    }
    LocalDateTime now = LocalDateTime.now();
    List<ActHiAttachment> actHiAttachments =
            attachments.stream()
                    .map(AttachmentDTO::toActHiAttachment)
                    .map(
                            actHiAttachment -> {
                              actHiAttachment.setProcInstId(processInstanceId);
                              actHiAttachment.setTaskId(taskId);
                              actHiAttachment.setTime(now);
                              return actHiAttachment;
                            })
                    .collect(Collectors.toList());
    attachmentService.saveBatch(actHiAttachments);
  }
}

