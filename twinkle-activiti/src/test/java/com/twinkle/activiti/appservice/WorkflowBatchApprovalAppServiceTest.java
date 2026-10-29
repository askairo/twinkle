package com.twinkle.activiti.appservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.BatchApprovalDTO;
import com.twinkle.activiti.domain.vo.BatchApprovalResultVO;
import com.twinkle.common.exception.ServiceException;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 批量审批：部分失败其余仍成功；无 Spring / 无真实事务。 */
class WorkflowBatchApprovalAppServiceTest {

  @Test
  void partialFailureKeepsOthersSuccessful() {
    WorkflowBatchItemAppService items = mock(WorkflowBatchItemAppService.class);
    doAnswer(
            inv -> {
              ApprovalInfo2DTO dto = inv.getArgument(0);
              if (Long.valueOf(2L).equals(dto.getBizId())) {
                throw new ServiceException("无权限办理此任务");
              }
              return null;
            })
        .when(items)
        .approveOne(any());

    WorkflowBatchApprovalAppService batch = new WorkflowBatchApprovalAppService(items);
    BatchApprovalDTO request = new BatchApprovalDTO();
    request.setItems(
        List.of(
            item("biz_application", 1L, 1),
            item("biz_application", 2L, 1),
            item("biz_application", 3L, 1)));

    BatchApprovalResultVO result = batch.batchApproval(request);

    assertEquals(2, result.getSuccessCount());
    assertEquals(1, result.getFailCount());
    assertEquals(3, result.getDetails().size());
    assertTrue(result.getDetails().get(0).isSuccess());
    assertFalse(result.getDetails().get(1).isSuccess());
    assertEquals("无权限办理此任务", result.getDetails().get(1).getMessage());
    assertTrue(result.getDetails().get(2).isSuccess());
    verify(items, times(3)).approveOne(any());
  }

  @Test
  void incompleteItemCountedAsFailureWithoutCallingEngine() {
    WorkflowBatchItemAppService items = mock(WorkflowBatchItemAppService.class);
    doNothing().when(items).approveOne(any());
    WorkflowBatchApprovalAppService batch = new WorkflowBatchApprovalAppService(items);
    BatchApprovalDTO request = new BatchApprovalDTO();
    ApprovalInfo2DTO incomplete = new ApprovalInfo2DTO();
    incomplete.setBizModel("biz_application");
    request.setItems(List.of(incomplete, item("biz_application", 9L, 0)));

    BatchApprovalResultVO result = batch.batchApproval(request);

    assertEquals(1, result.getSuccessCount());
    assertEquals(1, result.getFailCount());
    assertFalse(result.getDetails().get(0).isSuccess());
    assertTrue(result.getDetails().get(0).getMessage().contains("不完整"));
    verify(items, times(1)).approveOne(any());
  }

  @Test
  void allSuccessReturnsZeroFailures() {
    WorkflowBatchItemAppService items = mock(WorkflowBatchItemAppService.class);
    doNothing().when(items).approveOne(any());
    WorkflowBatchApprovalAppService batch = new WorkflowBatchApprovalAppService(items);
    BatchApprovalDTO request = new BatchApprovalDTO();
    request.setItems(List.of(item("biz_supplier", 11L, 1), item("biz_supplier", 12L, 0)));

    BatchApprovalResultVO result = batch.batchApproval(request);

    assertEquals(2, result.getSuccessCount());
    assertEquals(0, result.getFailCount());
    assertTrue(result.getDetails().stream().allMatch(BatchApprovalResultVO.Item::isSuccess));
  }

  private static ApprovalInfo2DTO item(String model, Long id, int state) {
    ApprovalInfo2DTO dto = new ApprovalInfo2DTO();
    dto.setBizModel(model);
    dto.setBizId(id);
    dto.setState(state);
    dto.setRemark("batch-test");
    return dto;
  }
}
