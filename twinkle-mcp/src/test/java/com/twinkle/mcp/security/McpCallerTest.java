package com.twinkle.mcp.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.security.context.PermissionContextHolder;
import com.twinkle.common.utils.SecurityUtils;
import io.modelcontextprotocol.common.McpTransportContext;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class McpCallerTest {
  private final McpCaller caller = new McpCaller();

  /**
   * @param id synthetic identity @return fixture principal, not a credential source
   */
  private LoginUser login(long id) {
    var role = new SysRole();
    role.setRoleId(4L);
    role.setDataScope("5");
    role.setPermissions(Set.of("system:user:list"));
    var entity = new SysUser();
    entity.setUserId(id);
    entity.setUserName("fixture-" + id);
    entity.setPassword("synthetic-sensitive-marker");
    entity.setHistoryPwd("synthetic-history-marker");
    entity.setRoles(List.of(role));
    var user = new LoginUser();
    user.setUserId(id);
    user.setUser(entity);
    user.setToken("synthetic-login-session");
    user.setPermissions(Set.of("system:user:list"));
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    return user;
  }

  /**
   * @param transport SDK server-side metadata @return fixture request context
   */
  private McpSyncRequestContext context(McpTransportContext transport) {
    var ctx = mock(McpSyncRequestContext.class);
    when(ctx.transportContext()).thenReturn(transport);
    return ctx;
  }

  /** Clear all test-local thread state. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
    PermissionContextHolder.clearContext();
    RequestContextHolder.resetRequestAttributes();
  }

  /** Never accept worker-local fallback identities when server transport proof is absent. */
  @Test
  void missingTransportIdentityFailsClosed() {
    login(1);
    assertThrows(
        ServiceException.class,
        () -> caller.invoke(context(McpTransportContext.EMPTY), null, () -> "must not run"));
    SecurityContextHolder.clearContext();
    assertThrows(ServiceException.class, caller::capture);
  }

  /** HTTP authentication must have a typed, positive user ID and authenticated flag. */
  @Test
  void captureRequiresStrictAuthentication() {
    assertThrows(ServiceException.class, caller::capture);
    login(0);
    assertThrows(ServiceException.class, caller::capture);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken("anonymous", null, List.of()));
    assertThrows(ServiceException.class, caller::capture);
  }

  /** Restore the caller's thread/request/permission context after success and exception. */
  @Test
  void scopeUsesPerRequestIdentityAndRestoresState() {
    var original = login(9);
    var ctx = context(caller.capture());
    original.getUser().getRoles().getFirst().setDataScope("1");
    original.setPermissions(Set.of("*:*:*"));
    login(77);
    var previous = SecurityContextHolder.getContext();
    var attributes = new ServletRequestAttributes(new MockHttpServletRequest());
    RequestContextHolder.setRequestAttributes(attributes);
    PermissionContextHolder.setContext("previous");
    assertEquals(
        9L,
        caller.invoke(
            ctx,
            "system:user:list",
            () -> {
              assertNull(RequestContextHolder.getRequestAttributes());
              assertEquals("system:user:list", PermissionContextHolder.getContext());
              var user = SecurityUtils.requireLoginUser();
              assertNull(user.getToken());
              assertNull(user.getUser().getPassword());
              assertNull(user.getUser().getHistoryPwd());
              assertEquals("5", user.getUser().getRoles().getFirst().getDataScope());
              assertEquals(Set.of("system:user:list"), user.getPermissions());
              return user.getUserId();
            }));
    assertSame(previous, SecurityContextHolder.getContext());
    assertSame(attributes, RequestContextHolder.getRequestAttributes());
    assertEquals("previous", PermissionContextHolder.getContext());
    assertThrows(
        IllegalStateException.class,
        () ->
            caller.invoke(
                ctx,
                null,
                () -> {
                  throw new IllegalStateException("synthetic failure");
                }));
    assertEquals(77L, SecurityUtils.requireLoginUser().getUserId());
    assertSame(attributes, RequestContextHolder.getRequestAttributes());
    assertEquals("previous", PermissionContextHolder.getContext());
  }

  /** Reusing one worker never turns request B into request A, even after A fails. */
  @Test
  void workerReuseDoesNotLeakIdentity() throws Exception {
    login(9);
    var a = context(caller.capture());
    login(10);
    var b = context(caller.capture());
    try (var worker = Executors.newSingleThreadExecutor()) {
      assertEquals(
          9L,
          worker
              .submit(
                  () -> caller.invoke(a, null, () -> SecurityUtils.requireLoginUser().getUserId()))
              .get());
      assertNull(worker.submit(() -> SecurityUtils.getAuthentication()).get());
      worker
          .submit(
              () ->
                  assertThrows(
                      IllegalStateException.class,
                      () ->
                          caller.invoke(
                              a,
                              null,
                              () -> {
                                throw new IllegalStateException();
                              })))
          .get();
      assertEquals(
          10L,
          worker
              .submit(
                  () -> caller.invoke(b, null, () -> SecurityUtils.requireLoginUser().getUserId()))
              .get());
      assertNull(worker.submit(() -> SecurityUtils.getAuthentication()).get());
      assertNull(worker.submit(PermissionContextHolder::getContext).get());
    }
  }
}
