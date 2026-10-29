package com.twinkle.supplier.appservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.appservice.IProcessAppService;
import com.twinkle.activiti.appservice.WorkItemFactAppService;
import com.twinkle.activiti.appservice.WorkflowAccessAppService;
import com.twinkle.activiti.appservice.WorkflowParticipationAppService;
import com.twinkle.activiti.appservice.WorkflowRoleAppService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.supplier.domain.Supplier;
import com.twinkle.supplier.domain.SupplierContact;
import com.twinkle.supplier.service.SupplierService;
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
class SupplierSubmitTodoRemindTest {
  private SupplierService suppliers;
  private WorkflowAccessAppService access;
  private IProcessAppService processes;
  private WorkflowRoleAppService roles;
  private TodoRemindAppService todoRemind;
  private SupplierAppService app;

  @BeforeEach
  void setup() {
    suppliers = mock(SupplierService.class);
    access = mock(WorkflowAccessAppService.class);
    processes = mock(IProcessAppService.class);
    roles = mock(WorkflowRoleAppService.class);
    todoRemind = mock(TodoRemindAppService.class);
    app =
        new SupplierAppService(
            suppliers,
            mock(CodeReferenceAppService.class),
            mock(WorkflowParticipationAppService.class),
            mock(WorkItemFactAppService.class),
            access,
            processes,
            roles,
            mock(SupplierAttachmentAppService.class),
            todoRemind);
    SysUser user = new SysUser();
    user.setUserId(42L);
    user.setUserName("fixture_owner");
    user.setNickName("Owner");
    LoginUser actor =
        new LoginUser(42L, 1L, user, Set.of("supplier:submit", "supplier:query"), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  @AfterEach
  void cleanup() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void initialSubmitSyncsReminderForFirstApprover() {
    Supplier draft = new Supplier();
    draft.setId(5L);
    draft.setApplicantId(42L);
    draft.setApprovalStatus("draft");
    draft.setSupplierName("Acme");
    draft.setRevision(1L);
    when(suppliers.lock(5L)).thenReturn(draft);
    SupplierContact contact = new SupplierContact();
    contact.setName("Alice");
    contact.setPhone("13800000000");
    when(suppliers.contacts(5L)).thenReturn(List.of(contact));
    when(roles.requireRoles(any(), any())).thenReturn(new HashMap<>());
    when(suppliers.changeStatus(any())).thenReturn(1);

    app.submit(5L);

    verify(processes).submit(any());
    verify(todoRemind).syncAfterWorkflow(SupplierAppService.BIZ_MODEL, 5L);
  }
}
