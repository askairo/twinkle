package com.twinkle.workbench;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.workbench.appservice.WorkbenchCountAppService;
import com.twinkle.workbench.service.TodoCountFetcher;
import com.twinkle.workbench.vo.TodoVO;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class WorkbenchCountAppServiceTest {
  /**
   * @param id synthetic authenticated identity
   */
  private void login(long id) {
    var user = new LoginUser();
    user.setUserId(id);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
  }

  /** Clear all fixture identity state. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  /** No anonymous/invalid identity may reach a business fetcher. */
  @Test
  void anonymousFailsBeforeFetching() {
    var fetcher = mock(TodoCountFetcher.class);
    var service = new WorkbenchCountAppService(List.of(fetcher));
    assertThrows(ServiceException.class, () -> service.getMyCounts(9L, false));
    login(0);
    assertThrows(ServiceException.class, () -> service.getMyCounts(0L, false));
    verifyNoInteractions(fetcher);
  }

  /** Caller-supplied ID and includeOther cannot delegate to another user's scope. */
  @Test
  void deniesDelegationAndOtherCounts() {
    login(9);
    var fetcher = mock(TodoCountFetcher.class);
    var service = new WorkbenchCountAppService(List.of(fetcher));
    assertThrows(AccessDeniedException.class, () -> service.getMyCounts(1L, false));
    assertThrows(AccessDeniedException.class, () -> service.getMyCounts(9L, true));
    verifyNoInteractions(fetcher);
  }

  /** Missing mandatory parameters fail before querying. */
  @Test
  void requiresUserId() {
    login(9);
    assertThrows(
        IllegalArgumentException.class,
        () -> new WorkbenchCountAppService(List.of()).getMyCounts(null, false));
  }

  /** A scaffold without business plugins has a valid empty personal workbench. */
  @Test
  void emptyPluginsAreValid() {
    login(9);
    var result = new WorkbenchCountAppService(null).getMyCounts(9L, null);
    assertEquals(9L, result.userId());
    assertTrue(result.myTodoList().isEmpty());
    assertTrue(result.otherTodoList().isEmpty());
  }

  /** Personal counts retain null-safe order and never call the other-user extension. */
  @Test
  void aggregatesOnlyCallerWithNullSafeOrdering() {
    login(9);
    var a = mock(TodoCountFetcher.class);
    var b = mock(TodoCountFetcher.class);
    var c = mock(TodoCountFetcher.class);
    when(a.fetchTodoCounts(9L))
        .thenReturn(TodoVO.builder().pendingCount(2).sn(null).businessKey("late").build());
    when(b.fetchTodoCounts(9L))
        .thenReturn(TodoVO.builder().pendingCount(1).sn(1).businessKey("first").build());
    when(c.fetchTodoCounts(9L)).thenReturn(null);
    var result = new WorkbenchCountAppService(List.of(a, b, c)).getMyCounts(9L, false);
    assertEquals(
        List.of("first", "late"),
        result.myTodoList().stream().map(item -> item.businessKey()).toList());
    assertEquals(2, result.myTodoList().get(1).pendingCount());
    assertTrue(result.otherTodoList().isEmpty());
    verify(a, never()).otherTodoCounts(anyLong());
    verify(b, never()).otherTodoCounts(anyLong());
    assertThrows(UnsupportedOperationException.class, () -> result.myTodoList().clear());
  }
}
