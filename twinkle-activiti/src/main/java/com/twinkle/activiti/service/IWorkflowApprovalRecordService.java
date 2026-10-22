package com.twinkle.activiti.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.activiti.domain.WorkflowApprovalRecord;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordQueryDTO;
import com.twinkle.activiti.domain.vo.WorkflowApprovalRecordVO;

/**
 * 流程审批记录Service接口
 * 
 * @author jacky
 * @date 2025-06-24
 */
public interface IWorkflowApprovalRecordService extends IService<WorkflowApprovalRecord> {

  /**
   * 查询流程审批记录列表
   *
   * @param  workflowApprovalRecordQueryDTO 查询入参
   * @return 流程审批记录
   */
  public List<WorkflowApprovalRecordVO> list(WorkflowApprovalRecordQueryDTO workflowApprovalRecordQueryDTO);

}

