package com.twinkle.bizexample.appservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import org.junit.jupiter.api.Test;

/** 供应商驳回后才 sync，新目标 assignee 由 syncAfterWorkflow 按引擎 active task 重建。 */
class BizExampleTodoRemindHookTest {
  @Test
  void rollbackKeepsValidationWithoutSync() {
    BizExampleAppService bizExamples = mock(BizExampleAppService.class);
    TodoRemindAppService todoRemind = mock(TodoRemindAppService.class);
    BizExampleWorkflowAppService workflow =
        new BizExampleWorkflowAppService(bizExamples, todoRemind);
    ApprovalInfo2DTO dto = new ApprovalInfo2DTO();
    dto.setBizId(5L);
    dto.setBizModel("biz_example");
    workflow.doBizRollback(dto);
    verify(bizExamples).requireApprovable(dto);
    verify(bizExamples).approvalResult(dto, true);
    verify(todoRemind, never()).syncAfterWorkflow(anyString(), anyLong());
  }

  @Test
  void afterRollbackSyncsReminderForNewAssignee() {
    BizExampleAppService bizExamples = mock(BizExampleAppService.class);
    TodoRemindAppService todoRemind = mock(TodoRemindAppService.class);
    BizExampleWorkflowAppService workflow =
        new BizExampleWorkflowAppService(bizExamples, todoRemind);
    ApprovalInfo2DTO dto = new ApprovalInfo2DTO();
    dto.setBizId(5L);
    workflow.doBizAfterRollback(dto);
    verify(todoRemind).syncAfterWorkflow("biz_example", 5L);
  }
}
