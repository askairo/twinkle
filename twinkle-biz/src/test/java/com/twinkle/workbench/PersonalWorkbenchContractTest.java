package com.twinkle.workbench;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.PageHelper;
import com.twinkle.activiti.appservice.WorkItemFactAppService;
import com.twinkle.activiti.domain.vo.WorkItemFactVO;
import com.twinkle.bizexample.appservice.BizExampleAppService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.domain.model.WorkbenchBusinessSummary;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.workbench.appservice.PersonalWorkbenchAppService;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/** No external services; personal active facts and public visibility seams only. */
class PersonalWorkbenchContractTest {
  private final WorkItemFactAppService facts = mock(WorkItemFactAppService.class);
  private final BizExampleAppService bizExamples = mock(BizExampleAppService.class);
  private final Map<String, List<WorkItemFactVO>> rows = new HashMap<>();
  private PersonalWorkbenchAppService app;

  /** Install a current caller and real bounded-window semantics. */
  @BeforeEach
  void setup() {
    login(52, Set.of("bizExample:list", "bizExample:query"));
    app = new PersonalWorkbenchAppService(facts, bizExamples, 2);
    when(facts.window(anyString(), anyLong(), anyInt()))
        .thenAnswer(
            c -> {
              var all = rows.getOrDefault(c.getArgument(0), List.of());
              int from = (int) Math.min((long) c.getArgument(1), all.size());
              return all.subList(from, Math.min(all.size(), from + (int) c.getArgument(2)));
            });
    when(bizExamples.workbenchRows(anyList(), isNull()))
        .thenAnswer(c -> summaries(c.getArgument(0)));
  }

  /**
   * @param id fixture actor @param permissions existing permissions
   */
  private void login(long id, Set<String> permissions) {
    var actor = new LoginUser();
    actor.setUserId(id);
    actor.setPermissions(permissions);
    var user = new SysUser();
    user.setUserName("fixture");
    actor.setUser(user);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  /**
   * @param ids authorized IDs @return minimal fixture summaries
   */
  private List<WorkbenchBusinessSummary> summaries(List<Long> ids) {
    return ids.stream()
        .map(id -> new WorkbenchBusinessSummary(id, null, "fixture", "fixture", "in_review"))
        .toList();
  }

  /**
   * @param model model @param id exact ID @param action action @return already grouped engine fact
   */
  private WorkItemFactVO fact(String model, long id, String action) {
    return new WorkItemFactVO(model, id, action);
  }

  /** Clean thread-local fixtures. */
  @AfterEach
  void clear() {
    PageHelper.clearPage();
    SecurityContextHolder.clearContext();
  }

  /** Positive groups only; source windows are fully counted. */
  @Test
  void positiveActionsAcrossWindows() {
    rows.put(
        "biz_example",
        List.of(
            fact("biz_example", 1, "approve"),
            fact("biz_example", 2, "approve"),
            fact("biz_example", 3, "resubmit")));
    var result = app.summary(Map.of());
    assertEquals(3, result.total());
    assertEquals(1, result.groups().size());
    assertEquals(
        List.of(2L, 1L),
        result.groups().getFirst().actions().stream().map(a -> a.count()).toList());
    verify(facts).window("biz_example", 2, 2);
  }

  /** Empty businesses do not create gray zero entry points. */
  @Test
  void emptySummaryHasNoGroups() {
    var result = app.summary(Map.of());
    assertTrue(result.groups().isEmpty());
    assertEquals(0, result.total());
  }

  /** No supplier permission means no supplier facts or summary leakage. */
  @Test
  void unavailableBusinessNotQueried() {
    login(52, Set.of());
    app.summary(Map.of());
    verifyNoInteractions(bizExamples);
    verify(facts, never()).window(eq("biz_example"), anyLong(), anyInt());
  }

  /** Business visibility is applied before numbers contribute. */
  @Test
  void hiddenDocumentsDoNotCount() {
    rows.put("biz_example", List.of(fact("biz_example", 1, "approve")));
    when(bizExamples.workbenchRows(anyList(), isNull())).thenReturn(List.of());
    var result = app.summary(Map.of());
    assertTrue(result.groups().isEmpty());
    assertEquals(0, result.total());
  }

  /**
   * Different active actions on one document are counted per action, never summed into a unique
   * total.
   */
  @Test
  void documentCanAppearInBothActions() {
    rows.put(
        "biz_example",
        List.of(fact("biz_example", 42, "approve"), fact("biz_example", 42, "resubmit")));
    var result = app.summary(Map.of());
    assertEquals(1, result.total());
    assertEquals(
        List.of(1L, 1L),
        result.groups().getFirst().actions().stream().map(a -> a.count()).toList());
  }

  /** Deduplication survives a document split across fact windows without an all-ID collection. */
  @Test
  void totalDeduplicatesAcrossWindowBoundary() {
    rows.put(
        "biz_example",
        List.of(
            fact("biz_example", 41, "approve"),
            fact("biz_example", 42, "approve"),
            fact("biz_example", 42, "resubmit")));
    var result = app.summary(Map.of());
    assertEquals(2, result.total());
    assertEquals(
        List.of(2L, 1L),
        result.groups().getFirst().actions().stream().map(a -> a.count()).toList());
  }

  /** Broken ordering fails explicitly instead of inflating a total. */
  @Test
  void unsortedSourceFailsClosed() {
    rows.put(
        "biz_example",
        List.of(fact("biz_example", 42, "approve"), fact("biz_example", 41, "approve")));
    assertThrows(IllegalStateException.class, () -> app.summary(Map.of()));
    assertNull(PageHelper.getLocalPage());
  }

  /** Old clients retain an array, with a same-response distinct total added. */
  @Test
  void controllerKeepsGroupsAndAddsTotal() {
    rows.put(
        "biz_example",
        List.of(fact("biz_example", 42, "approve"), fact("biz_example", 42, "resubmit")));
    var response =
        new com.twinkle.workbench.controller.PersonalWorkbenchController(app).todos(Map.of());
    assertInstanceOf(List.class, response.getData());
    assertEquals(1L, response.getTodoTotal());
    assertTrue(app.capabilities().documentTotal());
  }

  /** One failing source cannot masquerade as successful zero/partial data. */
  @Test
  void providerFailureIsNotEmpty() {
    rows.put("biz_example", List.of(fact("biz_example", 1, "approve")));
    when(bizExamples.workbenchRows(anyList(), isNull()))
        .thenThrow(new IllegalStateException("fixture"));
    assertThrows(IllegalStateException.class, () -> app.summary(Map.of()));
    assertNull(PageHelper.getLocalPage());
  }

  /** Root must not send another subject or includeOther. */
  @Test
  void noExternalIdentityEvenForRoot() {
    login(1, Set.of("*:*:*"));
    for (String key : List.of("userId", "personParam", "includeOther", "view", "keyword"))
      assertEquals(
          400, assertThrows(ServiceException.class, () -> app.summary(Map.of(key, "1"))).getCode());
    verifyNoInteractions(facts);
  }

  /** Every failure clears inherited paging. */
  @Test
  void badInputClearsPaging() {
    PageHelper.startPage(2, 30);
    assertThrows(ServiceException.class, () -> app.summary(Map.of("userId", "2")));
    assertNull(PageHelper.getLocalPage());
  }

  /** Anonymous callers cannot reach any fact provider. */
  @Test
  void anonymousRejected() {
    SecurityContextHolder.clearContext();
    PageHelper.startPage(2, 30);
    assertThrows(ServiceException.class, () -> app.summary(Map.of()));
    assertNull(PageHelper.getLocalPage());
    verifyNoInteractions(facts);
  }

  /** Capability version distinguishes the removed three-view contract. */
  @Test
  void declaresActionContract() {
    assertEquals(2, app.capabilities().version());
    assertEquals("personal-actions", app.capabilities().mode());
  }
}
