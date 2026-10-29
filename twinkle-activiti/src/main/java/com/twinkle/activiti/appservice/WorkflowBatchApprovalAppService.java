package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.BatchApprovalDTO;
import com.twinkle.activiti.domain.vo.BatchApprovalResultVO;
import com.twinkle.common.exception.ServiceException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 通用批量通过/驳回编排层（紧邻 {@link AbstractWorkflowService}）。
 *
 * <p>逐条委托 {@link WorkflowBatchItemAppService} 开独立事务，再进入既有单条入口；
 * 业务 Controller 只调本通用 API，禁止按业务复制批量推进。
 *
 * @author twinkle
 */
@Service
@RequiredArgsConstructor
public class WorkflowBatchApprovalAppService {
  private static final Logger log = LoggerFactory.getLogger(WorkflowBatchApprovalAppService.class);

  private final WorkflowBatchItemAppService items;

  /**
   * 批量办理：部分失败其余继续，返回成功/失败计数与明细。
   *
   * <p>空列表由 DTO 校验拒绝；无权限/状态不符的条目记入失败明细，不中断整批。
   *
   * @param request 批量请求
   * @return 汇总结果
   */
  public BatchApprovalResultVO batchApproval(BatchApprovalDTO request) {
    List<ApprovalInfo2DTO> list = request.getItems();
    List<BatchApprovalResultVO.Item> details = new ArrayList<>(list.size());
    int success = 0;
    int fail = 0;
    for (ApprovalInfo2DTO dto : list) {
      String model = dto == null ? null : dto.getBizModel();
      Long bizId = dto == null ? null : dto.getBizId();
      if (dto == null || bizId == null || dto.getState() == null) {
        fail++;
        details.add(
            BatchApprovalResultVO.Item.builder()
                .bizModel(model)
                .bizId(bizId)
                .success(false)
                .message("审批入参不完整（bizId/state 必填）")
                .build());
        continue;
      }
      try {
        items.approveOne(dto);
        success++;
        details.add(
            BatchApprovalResultVO.Item.builder()
                .bizModel(dto.getBizModel())
                .bizId(bizId)
                .success(true)
                .message("成功")
                .build());
      } catch (Exception ex) {
        fail++;
        String message = resolveMessage(ex);
        log.warn(
            "[batch-approval] 单条失败, bizModel={}, bizId={}, msg={}",
            dto.getBizModel(),
            bizId,
            message);
        details.add(
            BatchApprovalResultVO.Item.builder()
                .bizModel(dto.getBizModel())
                .bizId(bizId)
                .success(false)
                .message(message)
                .build());
      }
    }
    log.info("[batch-approval] 完成, success={}, fail={}", success, fail);
    return BatchApprovalResultVO.builder()
        .successCount(success)
        .failCount(fail)
        .details(details)
        .build();
  }

  private static String resolveMessage(Exception ex) {
    if (ex instanceof ServiceException) {
      String message = ex.getMessage();
      return message == null || message.isBlank() ? "业务校验失败" : message;
    }
    String message = ex.getMessage();
    return message == null || message.isBlank() ? "审批失败" : message;
  }
}
