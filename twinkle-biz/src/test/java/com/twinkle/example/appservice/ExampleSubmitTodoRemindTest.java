package com.twinkle.example.appservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.appservice.IProcessAppService;
import com.twinkle.activiti.appservice.WorkflowAccessAppService;
import com.twinkle.activiti.appservice.WorkflowRoleAppService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.example.domain.Example;
import com.twinkle.example.domain.ExampleContact;
import com.twinkle.example.service.ExampleService;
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
class ExampleSubmitTodoRemindTest {
  private ExampleService examples;
  private WorkflowAccessAppService access;
  private IProcessAppService processes;
  private WorkflowRoleAppService roles;
  private TodoRemindAppService todoRemind;
  private ExampleAppService app;

  @BeforeEach
  void setup() {
    examples = mock(ExampleService.class);
    access = mock(WorkflowAccessAppService.class);
    processes = mock(IProcessAppService.class);
    roles = mock(WorkflowRoleAppService.class);
    todoRemind = mock(TodoRemindAppService.class);
    app =
        new ExampleAppService(
            examples,
            mock(CodeReferenceAppService.class),
            access,
            processes,
            roles,
            mock(com.twinkle.common.appservice.CommonAttachmentReferenceAppService.class),
            mock(com.twinkle.system.appservice.FileStorageAppService.class),
            todoRemind,
            mock(org.springframework.transaction.PlatformTransactionManager.class));
    SysUser user = new SysUser();
    user.setUserId(42L);
    user.setUserName("fixture_owner");
    user.setNickName("Owner");
    LoginUser actor =
        new LoginUser(42L, 1L, user, Set.of("example:submit", "example:query"), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  @AfterEach
  void cleanup() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void initialSubmitSyncsReminderForFirstApprover() {
    Example draft = new Example();
    draft.setId(5L);
    draft.setApplicantId(42L);
    draft.setApprovalStatus("draft");
    draft.setBizExampleName("Acme");
    draft.setRevision(1L);
    when(examples.lock(5L)).thenReturn(draft);
    ExampleContact contact = new ExampleContact();
    contact.setName("Alice");
    contact.setPhone("13800000000");
    when(examples.contacts(5L)).thenReturn(List.of(contact));
    when(roles.requireRoles(any(), any())).thenReturn(new HashMap<>());
    when(examples.changeStatus(any())).thenReturn(1);

    app.submit(5L);

    verify(processes).submit(any());
    verify(todoRemind).syncAfterWorkflow(ExampleAppService.BIZ_MODEL, 5L);
  }
}
