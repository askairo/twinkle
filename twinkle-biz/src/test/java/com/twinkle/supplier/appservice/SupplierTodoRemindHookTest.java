package com.twinkle.supplier.appservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import org.junit.jupiter.api.Test;

/** 供应商驳回后才 sync，新目标 assignee 由 syncAfterWorkflow 按引擎 active task 重建。 */
class SupplierTodoRemindHookTest {
  @Test
  void rollbackKeepsValidationWithoutSync() {
    SupplierAppService suppliers = mock(SupplierAppService.class);
    TodoRemindAppService todoRemind = mock(TodoRemindAppService.class);
    SupplierWorkflowAppService workflow = new SupplierWorkflowAppService(suppliers, todoRemind);
    ApprovalInfo2DTO dto = new ApprovalInfo2DTO();
    dto.setBizId(5L);
    dto.setBizModel("biz_supplier");
    workflow.doBizRollback(dto);
    verify(suppliers).requireApprovable(dto);
    verify(suppliers).approvalResult(dto, true);
    verify(todoRemind, never()).syncAfterWorkflow(anyString(), anyLong());
  }

  @Test
  void afterRollbackSyncsReminderForNewAssignee() {
    SupplierAppService suppliers = mock(SupplierAppService.class);
    TodoRemindAppService todoRemind = mock(TodoRemindAppService.class);
    SupplierWorkflowAppService workflow = new SupplierWorkflowAppService(suppliers, todoRemind);
    ApprovalInfo2DTO dto = new ApprovalInfo2DTO();
    dto.setBizId(5L);
    workflow.doBizAfterRollback(dto);
    verify(todoRemind).syncAfterWorkflow("biz_supplier", 5L);
  }
}
