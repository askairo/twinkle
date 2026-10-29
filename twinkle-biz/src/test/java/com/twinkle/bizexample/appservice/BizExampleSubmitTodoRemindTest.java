package com.twinkle.bizexample.appservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.appservice.IProcessAppService;
import com.twinkle.activiti.appservice.WorkItemFactAppService;
import com.twinkle.activiti.appservice.WorkflowAccessAppService;
import com.twinkle.activiti.appservice.WorkflowParticipationAppService;
import com.twinkle.activiti.appservice.WorkflowRoleAppService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.bizexample.domain.BizExample;
import com.twinkle.bizexample.domain.BizExampleContact;
import com.twinkle.bizexample.service.BizExampleService;
import com.twinkle.system.appservice.CodeReferenceAppService;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/** 初次提交成功后须 sync 提醒项（受开关短路）。 */
class BizExampleSubmitTodoRemindTest {
  private BizExampleService bizExamples;
  private WorkflowAccessAppService access;
  private IProcessAppService processes;
  private WorkflowRoleAppService roles;
  private TodoRemindAppService todoRemind;
  private BizExampleAppService app;

  @BeforeEach
  void setup() {
    bizExamples = mock(BizExampleService.class);
    access = mock(WorkflowAccessAppService.class);
    processes = mock(IProcessAppService.class);
    roles = mock(WorkflowRoleAppService.class);
    todoRemind = mock(TodoRemindAppService.class);
    app =
        new BizExampleAppService(
            bizExamples,
            mock(CodeReferenceAppService.class),
            mock(WorkflowParticipationAppService.class),
            mock(WorkItemFactAppService.class),
            access,
            processes,
            roles,
            mock(BizExampleAttachmentAppService.class),
            todoRemind);
    SysUser user = new SysUser();
    user.setUserId(42L);
    user.setUserName("fixture_owner");
    user.setNickName("Owner");
    LoginUser actor =
        new LoginUser(42L, 1L, user, Set.of("bizExample:submit", "bizExample:query"), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  @AfterEach
  void cleanup() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void initialSubmitSyncsReminderForFirstApprover() {
    BizExample draft = new BizExample();
    draft.setId(5L);
    draft.setApplicantId(42L);
    draft.setApprovalStatus("draft");
    draft.setBizExampleName("Acme");
    draft.setRevision(1L);
    when(bizExamples.lock(5L)).thenReturn(draft);
    BizExampleContact contact = new BizExampleContact();
    contact.setName("Alice");
    contact.setPhone("13800000000");
    when(bizExamples.contacts(5L)).thenReturn(List.of(contact));
    when(roles.requireRoles(any(), any())).thenReturn(new HashMap<>());
    when(bizExamples.changeStatus(any())).thenReturn(1);

    app.submit(5L);

    verify(processes).submit(any());
    verify(todoRemind).syncAfterWorkflow(BizExampleAppService.BIZ_MODEL, 5L);
  }
}
