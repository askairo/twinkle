package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.vo.ApprovalProgressVO;
import com.twinkle.activiti.domain.vo.ApprovalRecordGroupVO;
import com.twinkle.activiti.domain.vo.ApprovalRecordVO;
import java.util.List;

/**
 * 流程处理Service接口
 *
 * @author jackyfan
 * @date 2024-07-05
 */
public interface IProcessQueryAppService {
  public List<ApprovalRecordVO> selectApprovedTaskList(String processInstanceId);

  /**
   * 批量查询每个流程实例最新一条已完成审批记录。
   *
   * @param processInstanceIds 流程实例ID集合
   * @return 每个流程实例最新审批记录
   */
  public List<ApprovalRecordVO> selectLatestApprovedTaskList(List<String> processInstanceIds);

  public List<ApprovalRecordVO> selectApprovedTaskListWithAttachment(String processInstanceId);

  /**
   * 查询审批记录（带附件），并包含发起节点提交记录。
   *
   * <p>用于需要完整展示“发起/重申”链路的场景，避免首条发起记录因默认过滤条件丢失。
   *
   * @param processInstanceId 流程实例ID
   * @return 审批记录列表
   */
  public List<ApprovalRecordVO> selectApprovedTaskListWithAttachmentIncludeApplyNode(
      String processInstanceId);

  public List<ApprovalProgressVO> selectApprovalProgressList(String processInstanceId);

  public List<ApprovalRecordGroupVO> selectApprovedRecords(String processInstanceId);

}

