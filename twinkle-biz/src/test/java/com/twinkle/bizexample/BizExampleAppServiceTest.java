package com.twinkle.bizexample;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.twinkle.activiti.appservice.*;
import com.twinkle.bizexample.appservice.BizExampleAppService;
import com.twinkle.bizexample.domain.*;
import com.twinkle.bizexample.domain.dto.*;
import com.twinkle.bizexample.service.BizExampleService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.appservice.CodeReferenceAppService;
import java.util.*;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/** 应用层事务内决策的隔离契约；不冒充真实DB/引擎验收。 */
class BizExampleAppServiceTest {
  private BizExampleService bizExamples;
  private CodeReferenceAppService codes;
  private WorkflowParticipationAppService participation;
  private WorkflowAccessAppService access;
  private BizExampleAppService app;

  /** 准备独立认证上下文与模拟持久化。 */
  @BeforeEach
  void setup() {
    bizExamples = mock(BizExampleService.class);
    codes = mock(CodeReferenceAppService.class);
    participation = mock(WorkflowParticipationAppService.class);
    access = mock(WorkflowAccessAppService.class);
    app =
        new BizExampleAppService(
            bizExamples,
            codes,
            participation,
            mock(com.twinkle.activiti.appservice.WorkItemFactAppService.class),
            access,
            mock(IProcessAppService.class),
            mock(WorkflowRoleAppService.class),
            mock(com.twinkle.bizexample.appservice.BizExampleAttachmentAppService.class),
            mock(com.twinkle.todoremind.appservice.TodoRemindAppService.class));
    SysUser user = new SysUser();
    user.setUserId(42L);
    user.setUserName("fixture_owner");
    user.setNickName("Fixture owner");
    LoginUser actor = new LoginUser(42L, 1L, user, Set.of("bizExample:query"), List.of());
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
  private BizExampleDTO dto() {
    BizExampleDTO input = new BizExampleDTO();
    input.setBizExampleName(" Synthetic supplier ");
    return input;
  }

  /**
   * @return 本人既有草稿
   */
  private BizExample draft() {
    BizExample row = new BizExample();
    row.setId(5L);
    row.setApplicantId(42L);
    row.setApprovalStatus("draft");
    row.setRevision(3L);
    return row;
  }

  /** 申请人/编号/状态/审计来自服务器，创建不冒充提交。 */
  @Test
  void createsServerOwnedDraft() {
    when(codes.generate("bizExample")).thenReturn("SUP000000001");
    when(bizExamples.create(any(BizExample.class)))
        .thenAnswer(
            inv -> {
              inv.<BizExample>getArgument(0).setId(5L);
              return true;
            });
    assertEquals("5", app.create(dto()));
    var capture = ArgumentCaptor.forClass(BizExample.class);
    verify(bizExamples).create(capture.capture());
    BizExample row = capture.getValue();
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
    BizExampleDTO input = dto();
    var contact = new BizExampleDTO.ContactDTO();
    contact.setId(999L);
    input.setContacts(List.of(contact));
    assertThrows(ServiceException.class, () -> app.create(input));
    verifyNoInteractions(codes);
    verify(bizExamples, never()).create(any(BizExample.class));
  }

  /** 先工作流锁再资料锁，过期版本不能落库。 */
  @Test
  void staleEditorRejectedBeforeWrite() {
    when(bizExamples.lock(5L)).thenReturn(draft());
    BizExampleDTO input = dto();
    input.setRevision(2L);
    assertThrows(ServiceException.class, () -> app.update(5L, input));
    var order = inOrder(access, bizExamples);
    order.verify(access).lockWorkflow("biz_example", 5L);
    order.verify(bizExamples).lock(5L);
    verify(bizExamples, never()).updateDraft(any());
  }

  /** 当前申请人也不能修改审批中或通过资料。 */
  @Test
  void lockedBusinessStatesAreReadOnly() {
    for (String status : List.of("in_review", "approved")) {
      BizExample row = draft();
      row.setApprovalStatus(status);
      when(bizExamples.lock(5L)).thenReturn(row);
      BizExampleDTO input = dto();
      input.setRevision(3L);
      assertThrows(ServiceException.class, () -> app.update(5L, input));
    }
    verify(bizExamples, never()).updateDraft(any());
  }

  /** 不能通过伪造明细ID覆盖其他供应商，版本正确也不例外。 */
  @Test
  void crossBizExampleContactUpdateRejected() {
    when(bizExamples.lock(5L)).thenReturn(draft());
    when(bizExamples.contacts(5L)).thenReturn(List.of());
    BizExampleDTO input = dto();
    input.setRevision(3L);
    var contact = new BizExampleDTO.ContactDTO();
    contact.setId(99L);
    input.setContacts(List.of(contact));
    assertThrows(ServiceException.class, () -> app.update(5L, input));
    verify(bizExamples, never()).updateDraft(any());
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
    Page<BizExample> rows = new Page<>(2, 10);
    rows.setTotal(25);
    rows.add(draft());
    when(bizExamples.visible(any()))
        .thenAnswer(
            inv -> {
              assertEquals(2, PageHelper.getLocalPage().getPageNum());
              BizExampleFilter scope = inv.getArgument(0);
              assertEquals(42L, scope.getUserId());
              assertFalse(scope.isManager());
              assertTrue(scope.isSharedReader());
              assertEquals(List.of(5L), scope.getParticipatedIds());
              return rows;
            });
    PageHelper.startPage(2, 10);
    var views = app.list(new BizExampleQueryDTO());
    assertEquals(25, ((Page<?>) views).getTotal());
    assertNull(PageHelper.getLocalPage());
  }

  /** 范围查询异常后仍须清理分页，不影响下一个请求。 */
  @Test
  void failedScopeLookupClearsPagination() {
    when(participation.currentBusinessIds(anyString()))
        .thenThrow(new ServiceException("fixture failure"));
    PageHelper.startPage(2, 10);
    assertThrows(ServiceException.class, () -> app.list(new BizExampleQueryDTO()));
    assertNull(PageHelper.getLocalPage());
  }

  /** 陌生人的草稿不能修改或删除。 */
  @Test
  void ownershipProtectsDraftDeletion() {
    BizExample row = draft();
    row.setApplicantId(999L);
    when(bizExamples.lock(5L)).thenReturn(row);
    assertThrows(ServiceException.class, () -> app.delete(5L));
    verify(bizExamples, never()).deleteDraft(anyLong());
  }
}
