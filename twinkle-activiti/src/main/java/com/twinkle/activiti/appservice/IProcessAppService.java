package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.HandoverInfoDTO;
import com.twinkle.activiti.domain.dto.StartWorkflowDTO;

/**
 * 流程处理Service接口
 *
 * @author jackyfan
 * @date 2024-07-05
 */
public interface IProcessAppService {

  public String submit(StartWorkflowDTO startWorkflowDTO);

  public void approval(ApprovalInfo2DTO approvalInfo2DTO);

  public void rollback(ApprovalInfo2DTO approvalInfo2DTO);

  public void invalid(ApprovalInfo2DTO approvalInfo2DTO);

  public void handover(HandoverInfoDTO handoverInfoDTO);

}

