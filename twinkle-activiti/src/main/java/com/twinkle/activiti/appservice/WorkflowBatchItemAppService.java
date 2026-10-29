package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 批量审批中的单条推进：每条独立 {@link Propagation#REQUIRES_NEW} 事务，
 * 失败只回滚本条，不影响同批其余项。
 *
 * <p>仍走 {@link WorkflowEntryAppService#approval}，从而复用权限、驳回目标与
 * {@link AbstractWorkflowService} 业务钩子，禁止业务层另写一套推进。
 *
 * @author twinkle
 */
@Service
@RequiredArgsConstructor
public class WorkflowBatchItemAppService {
  private final WorkflowEntryAppService entry;

  /**
   * 在新事务中办理一条审批。
   *
   * @param dto 单条审批入参（bizModel/bizId/state 等）
   */
  @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
  public void approveOne(ApprovalInfo2DTO dto) {
    entry.approval(dto);
  }
}
