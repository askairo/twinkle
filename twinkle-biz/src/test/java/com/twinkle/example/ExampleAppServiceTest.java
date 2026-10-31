package com.twinkle.example;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.twinkle.activiti.appservice.*;
import com.twinkle.activiti.appservice.WorkItemFactAppService;
import com.twinkle.activiti.appservice.WorkflowParticipationAppService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.example.appservice.ExampleAppService;
import com.twinkle.example.appservice.ExampleQueryAppService;
import com.twinkle.example.domain.*;
import com.twinkle.example.domain.dto.*;
import com.twinkle.example.service.ExampleService;
import com.twinkle.system.appservice.CodeReferenceAppService;
import java.util.*;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/** 应用层事务内决策的隔离契约；不冒充真实DB/引擎验收。 */
class ExampleAppServiceTest {
  private ExampleService examples;
  private CodeReferenceAppService codes;
  private WorkflowParticipationAppService participation;
  private WorkflowAccessAppService access;
  private ExampleAppService app;
  private ExampleQueryAppService queries;

  /** 准备独立认证上下文与模拟持久化。 */
  @BeforeEach
  void setup() {
    examples = mock(ExampleService.class);
    codes = mock(CodeReferenceAppService.class);
    participation = mock(WorkflowParticipationAppService.class);
    access = mock(WorkflowAccessAppService.class);
    var personalFacts = mock(WorkItemFactAppService.class);
    var relations = mock(com.twinkle.common.appservice.CommonAttachmentReferenceAppService.class);
    app =
        new ExampleAppService(
            examples,
            codes,
            access,
            mock(IProcessAppService.class),
            mock(WorkflowRoleAppService.class),
            relations,
            mock(com.twinkle.system.appservice.FileStorageAppService.class),
            mock(com.twinkle.todoremind.appservice.TodoRemindAppService.class),
            mock(org.springframework.transaction.PlatformTransactionManager.class));
    queries =
        new ExampleQueryAppService(
            examples,
            participation,
            personalFacts,
            relations,
            mock(com.twinkle.common.appservice.ReportTaskAppService.class),
            mock(org.springframework.beans.factory.ObjectProvider.class));
    SysUser user = new SysUser();
    user.setUserId(42L);
    user.setUserName("fixture_owner");
    user.setNickName("Fixture owner");
    LoginUser actor = new LoginUser(42L, 1L, user, Set.of("example:query"), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  /** 线程复用不能泄露身份或分页。 */
  @AfterEach
  void cleanup() {
    SecurityContextHolder.clearContext();
    PageHelper.clearPage();
  }

  /**
   * @return 最小草稿
   */
  private ExampleDTO dto() {
    ExampleDTO input = new ExampleDTO();
    input.setBizExampleName(" Synthetic supplier ");
    return input;
  }

  /**
   * @return 本人既有草稿
   */
  private Example draft() {
    Example row = new Example();
    row.setId(5L);
    row.setApplicantId(42L);
    row.setApprovalStatus("draft");
    row.setRevision(3L);
    return row;
  }

  /** 申请人/编号/状态/审计来自服务器，创建不冒充提交。 */
  @Test
  void createsServerOwnedDraft() {
    when(codes.generate("example")).thenReturn("SUP000000001");
    when(examples.create(any(Example.class)))
        .thenAnswer(
            inv -> {
              inv.<Example>getArgument(0).setId(5L);
              return true;
            });
    assertEquals("5", app.create(dto()));
    var capture = ArgumentCaptor.forClass(Example.class);
    verify(examples).create(capture.capture());
    Example row = capture.getValue();
    assertEquals(42L, row.getApplicantId());
    assertEquals("draft", row.getApprovalStatus());
    assertEquals("SUP000000001", row.getBizExampleCode());
    assertEquals("fixture_owner", row.getCreateBy());
    assertEquals(0L, row.getRevision());
    verifyNoInteractions(access);
  }

  /** 新建不能带入别人的联系人ID。 */
  @Test
  void forgedContactCannotBeInserted() {
    ExampleDTO input = dto();
    var contact = new ExampleDTO.ContactDTO();
    contact.setId(999L);
    input.setContacts(List.of(contact));
    assertThrows(ServiceException.class, () -> app.create(input));
    verifyNoInteractions(codes);
    verify(examples, never()).create(any(Example.class));
  }

  /** 先工作流锁再资料锁，过期版本不能落库。 */
  @Test
  void staleEditorRejectedBeforeWrite() {
    when(examples.lock(5L)).thenReturn(draft());
    ExampleDTO input = dto();
    input.setRevision(2L);
    assertThrows(ServiceException.class, () -> app.update(5L, input));
    var order = inOrder(access, examples);
    order.verify(access).lockWorkflow("biz_example", 5L);
    order.verify(examples).lock(5L);
    verify(examples, never()).updateDraft(any());
  }

  /** 当前申请人也不能修改审批中或通过资料。 */
  @Test
  void lockedBusinessStatesAreReadOnly() {
    for (String status : List.of("in_review", "approved")) {
      Example row = draft();
      row.setApprovalStatus(status);
      when(examples.lock(5L)).thenReturn(row);
      ExampleDTO input = dto();
      input.setRevision(3L);
      assertThrows(ServiceException.class, () -> app.update(5L, input));
    }
    verify(examples, never()).updateDraft(any());
  }

  /** 不能通过伪造明细ID覆盖其他供应商，版本正确也不例外。 */
  @Test
  void crossExampleContactUpdateRejected() {
    when(examples.lock(5L)).thenReturn(draft());
    when(examples.contacts(5L)).thenReturn(List.of());
    ExampleDTO input = dto();
    input.setRevision(3L);
    var contact = new ExampleDTO.ContactDTO();
    contact.setId(99L);
    input.setContacts(List.of(contact));
    assertThrows(ServiceException.class, () -> app.update(5L, input));
    verify(examples, never()).updateDraft(any());
  }

  /** 范围预查询不消耗分页，实际记录查询再恢复分页且最后清理。 */
  @Test
  void scopeLookupDoesNotConsumeSupplierPagination() {
    when(participation.currentBusinessIds("biz_example"))
        .thenAnswer(
            inv -> {
              assertNull(PageHelper.getLocalPage());
              return List.of(5L);
            });
    Page<Example> rows = new Page<>(2, 10);
    rows.setTotal(25);
    rows.add(draft());
    when(examples.visible(any()))
        .thenAnswer(
            inv -> {
              assertEquals(2, PageHelper.getLocalPage().getPageNum());
              ExampleFilter scope = inv.getArgument(0);
              assertEquals(42L, scope.getUserId());
              assertFalse(scope.isManager());
              assertTrue(scope.isSharedReader());
              assertEquals(List.of(5L), scope.getParticipatedIds());
              return rows;
            });
    PageHelper.startPage(2, 10);
    var views = queries.list(new ExampleQueryDTO());
    assertEquals(25, ((Page<?>) views).getTotal());
    assertNull(PageHelper.getLocalPage());
  }

  /** 范围查询异常后仍须清理分页，不影响下一个请求。 */
  @Test
  void failedScopeLookupClearsPagination() {
    when(participation.currentBusinessIds(anyString()))
        .thenThrow(new ServiceException("fixture failure"));
    PageHelper.startPage(2, 10);
    assertThrows(ServiceException.class, () -> queries.list(new ExampleQueryDTO()));
    assertNull(PageHelper.getLocalPage());
  }

  /** 陌生人的草稿不能修改或删除。 */
  @Test
  void ownershipProtectsDraftDeletion() {
    Example row = draft();
    row.setApplicantId(999L);
    when(examples.lock(5L)).thenReturn(row);
    assertThrows(ServiceException.class, () -> app.delete(5L));
    verify(examples, never()).deleteDraft(anyLong());
  }
}
