package com.twinkle.demo.appservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.twinkle.activiti.appservice.IProcessAppService;
import com.twinkle.activiti.appservice.WorkItemFactAppService;
import com.twinkle.activiti.appservice.WorkflowAccessAppService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.demo.domain.Application;
import com.twinkle.demo.service.ApplicationService;
import com.twinkle.system.appservice.UserReferenceAppService;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/** 初次提交成功后须 sync 提醒项。 */
class ApplicationSubmitTodoRemindTest {
  private ApplicationService applications;
  private UserReferenceAppService users;
  private IProcessAppService processes;
  private WorkflowAccessAppService access;
  private TodoRemindAppService todoRemind;
  private ApplicationAppService app;

  @BeforeEach
  void setup() {
    applications = mock(ApplicationService.class);
    users = mock(UserReferenceAppService.class);
    processes = mock(IProcessAppService.class);
    access = mock(WorkflowAccessAppService.class);
    todoRemind = mock(TodoRemindAppService.class);
    app =
        new ApplicationAppService(
            applications, users, processes, access, mock(WorkItemFactAppService.class), todoRemind);
    SysUser user = new SysUser();
    user.setUserId(42L);
    user.setUserName("fixture_owner");
    user.setNickName("Owner");
    LoginUser actor = new LoginUser(42L, 1L, user, Set.of(), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  @AfterEach
  void cleanup() {
    SecurityContextHolder.clearContext();
  }

  @Test
  @SuppressWarnings("unchecked")
  void initialSubmitSyncsReminderForFirstApprover() {
    Application draft = new Application();
    draft.setId(9L);
    draft.setApplicantId(42L);
    draft.setStatus("draft");
    draft.setReviewMode("single");
    draft.setApprovalMode("single");
    draft.setReviewer("reviewer1");
    draft.setApprover("approver1");
    when(applications.getById(9L)).thenReturn(draft);
    SysUser reviewer = new SysUser();
    reviewer.setUserName("reviewer1");
    SysUser approver = new SysUser();
    approver.setUserName("approver1");
    when(users.requireActive("reviewer1")).thenReturn(reviewer);
    when(users.requireActive("approver1")).thenReturn(approver);
    LambdaUpdateChainWrapper<Application> chain = mock(LambdaUpdateChainWrapper.class);
    when(applications.lambdaUpdate()).thenReturn(chain);
    when(chain.eq(any(), any())).thenReturn(chain);
    when(chain.set(any(), any())).thenReturn(chain);
    when(chain.update()).thenReturn(true);

    app.submit(9L);

    verify(processes).submit(any());
    verify(todoRemind).syncAfterWorkflow(ApplicationAppService.BIZ_MODEL, 9L);
  }
}
