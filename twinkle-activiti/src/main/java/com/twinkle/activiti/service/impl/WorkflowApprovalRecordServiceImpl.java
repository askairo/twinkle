package com.twinkle.activiti.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.activiti.domain.WorkflowApprovalRecord;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordQueryDTO;
import com.twinkle.activiti.domain.vo.WorkflowApprovalRecordVO;
import com.twinkle.activiti.mapper.WorkflowApprovalRecordMapper;
import com.twinkle.activiti.service.IWorkflowApprovalRecordService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 流程审批记录Service业务层处理
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Service
public class WorkflowApprovalRecordServiceImpl
    extends ServiceImpl<WorkflowApprovalRecordMapper, WorkflowApprovalRecord>
    implements IWorkflowApprovalRecordService {

  @Override
  public List<WorkflowApprovalRecordVO> list(
      WorkflowApprovalRecordQueryDTO workflowApprovalRecordQueryDTO) {
    return baseMapper.selectWorkflowApprovalRecordVOList(workflowApprovalRecordQueryDTO);
  }
}
