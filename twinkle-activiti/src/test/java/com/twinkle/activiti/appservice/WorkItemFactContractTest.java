package com.twinkle.activiti.appservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.domain.WorkItemFact;
import com.twinkle.activiti.domain.WorkItemFactFilter;
import com.twinkle.activiti.service.WorkItemFactService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class WorkItemFactContractTest {
  private final WorkItemFactService service = mock(WorkItemFactService.class);
  private final WorkItemFactAppService app = new WorkItemFactAppService(service);

  /** Trusted fixture login. */
  @BeforeEach
  void login() {
    var actor = new LoginUser();
    actor.setUserId(51L);
    var user = new SysUser();
    user.setUserName("fixture");
    actor.setUser(user);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
    when(service.window(any())).thenReturn(List.of());
  }

  /** Clear identity. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  /** Identity is never passed by the consumer. */
  @Test
  void bindsCaller() {
    app.window("biz_example", 0, 2);
    var captor = ArgumentCaptor.forClass(WorkItemFactFilter.class);
    verify(service).window(captor.capture());
    assertEquals("fixture", captor.getValue().getUsername());
  }

  /** Bad model/limits cannot become SQL. */
  @Test
  void validatesWindow() {
    assertThrows(IllegalArgumentException.class, () -> app.window(null, 0, 1));
    assertThrows(IllegalArgumentException.class, () -> app.window("users", 0, 1));
    assertThrows(IllegalArgumentException.class, () -> app.window("biz_example", -1, 1));
    assertThrows(IllegalArgumentException.class, () -> app.window("biz_example", 0, 501));
  }

  /** Ordinary business reads retain their existing scope when no todo filter is requested. */
  @Test
  void normalQueryUnchanged() {
    assertNull(app.personalTaskIds("biz_example", null, null));
    verifyNoInteractions(service);
  }

  /** A forged person cannot redirect a normal user or root to someone else's inbox. */
  @Test
  void rejectsForeignPeople() {
    assertEquals(
        403,
        assertThrows(
                ServiceException.class,
                () -> app.personalTaskIds("biz_example", "approve", List.of(1L)))
            .getCode());
    assertThrows(
        ServiceException.class,
        () -> app.personalTaskIds("biz_example", "approve", List.of(51L, 52L)));
    verifyNoInteractions(service);
  }

  /** Person filtering must describe an actual action. */
  @Test
  void rejectsUnknownActions() {
    assertThrows(
        ServiceException.class, () -> app.personalTaskIds("biz_example", null, List.of(51L)));
    assertThrows(
        ServiceException.class, () -> app.personalTaskIds("biz_example", "other", List.of(51L)));
  }

  /** Same action/person pair returns exact active IDs only. */
  @Test
  void filtersAction() {
    var approve = new WorkItemFact();
    approve.setBizModel("biz_example");
    approve.setBizId(9007199254740993L);
    approve.setTaskKind("approve");
    var change = new WorkItemFact();
    change.setBizModel("biz_example");
    change.setBizId(2L);
    change.setTaskKind("resubmit");
    when(service.window(any())).thenReturn(List.of(approve, change));
    assertEquals(
        List.of(9007199254740993L), app.personalTaskIds("biz_example", "approve", List.of(51L)));
  }

  /** Empty pending intersection remains empty, not an unscoped query. */
  @Test
  void noTaskIsEmptyScope() {
    assertEquals(List.of(), app.personalTaskIds("biz_example", "resubmit", List.of(51L)));
  }

  /** Anonymous callers cannot read engine data. */
  @Test
  void anonymousFails() {
    SecurityContextHolder.clearContext();
    assertThrows(ServiceException.class, () -> app.window("biz_example", 0, 2));
    verifyNoInteractions(service);
  }

  /** SQL no longer scans started/handled history for the header. */
  @Test
  void onlyActiveGroupedFacts() throws Exception {
    try (var stream = getClass().getResourceAsStream("/mapper/activiti/WorkItemFactMapper.xml")) {
      var sql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
      assertTrue(sql.contains("act_ru_task"));
      assertTrue(sql.contains("GROUP BY w.biz_model,w.biz_id"));
      assertTrue(sql.contains("t.ASSIGNEE_=#{username}"));
      assertTrue(sql.contains("t.SUSPENSION_STATE_=1"));
      assertFalse(sql.contains("act_hi_"));
      assertFalse(sql.contains("${"));
    }
  }
}
