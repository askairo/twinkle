package com.twinkle.demo.appservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import org.junit.jupiter.api.Test;

/** 申请驳回提醒 sync 必须在引擎状态变更后。 */
class ApplicationTodoRemindHookTest {
  @Test
  void rollbackDoesNotSyncBeforeEngine() {
    ApplicationAppService applications = mock(ApplicationAppService.class);
    TodoRemindAppService todoRemind = mock(TodoRemindAppService.class);
    ApplicationWorkflowAppService workflow = new ApplicationWorkflowAppService(applications, todoRemind);
    ApprovalInfo2DTO dto = new ApprovalInfo2DTO();
    dto.setBizId(9L);
    dto.setBizModel(ApplicationAppService.BIZ_MODEL);
    workflow.doBizRollback(dto);
    verify(applications).approvalResult(dto, true);
    verify(todoRemind, never()).syncAfterWorkflow(anyString(), anyLong());
  }

  @Test
  void afterRollbackSyncsNewAssigneeTarget() {
    ApplicationAppService applications = mock(ApplicationAppService.class);
    TodoRemindAppService todoRemind = mock(TodoRemindAppService.class);
    ApplicationWorkflowAppService workflow = new ApplicationWorkflowAppService(applications, todoRemind);
    ApprovalInfo2DTO dto = new ApprovalInfo2DTO();
    dto.setBizId(9L);
    dto.setBizModel(ApplicationAppService.BIZ_MODEL);
    workflow.doBizAfterRollback(dto);
    verify(todoRemind).syncAfterWorkflow(ApplicationAppService.BIZ_MODEL, 9L);
  }
}
