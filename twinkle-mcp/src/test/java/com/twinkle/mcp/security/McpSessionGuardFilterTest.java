package com.twinkle.mcp.security;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.common.constant.Constants;
import com.twinkle.common.core.domain.model.LoginUser;
import jakarta.servlet.FilterChain;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class McpSessionGuardFilterTest {
  /**
   * @param id synthetic identity @param session synthetic platform login-session identifier
   */
  private void login(long id, String session) {
    var user = new LoginUser();
    user.setUserId(id);
    user.setToken(session);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
  }

  /** Clear thread identity. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  /**
   * @param method HTTP verb @param session optional MCP session @return fixture request
   */
  private MockHttpServletRequest request(String method, String session) {
    var req = new MockHttpServletRequest(method, "/mcp");
    if (session != null) req.addHeader("Mcp-Session-Id", session);
    return req;
  }

  /**
   * @param filter guard @param method verb @param session optional MCP session @param chain
   *     downstream @return response
   */
  private MockHttpServletResponse call(
      McpSessionGuardFilter filter, String method, String session, FilterChain chain)
      throws Exception {
    var res = new MockHttpServletResponse();
    filter.doFilter(request(method, session), res, chain);
    return res;
  }

  /**
   * @param filter guard @param id generated MCP session
   */
  private void initialize(McpSessionGuardFilter filter, String id) throws Exception {
    assertEquals(
        200,
        call(
                filter,
                "POST",
                null,
                (req, res) ->
                    ((jakarta.servlet.http.HttpServletResponse) res)
                        .setHeader("Mcp-Session-Id", id))
            .getStatus());
  }

  /** Anonymous or non-session-backed principals cannot initialize MCP. */
  @Test
  void requiresPlatformLoginSession() throws Exception {
    var guard = new McpSessionGuardFilter(Clock.systemUTC(), Duration.ofMinutes(10), 2);
    assertEquals(
        401, call(guard, "POST", null, (a, b) -> fail("anonymous reached MCP")).getStatus());
    login(9, null);
    assertEquals(
        401,
        call(guard, "POST", null, (a, b) -> fail("missing login session reached MCP")).getStatus());
  }

  /** GET, POST, DELETE and replay paths cannot reuse another user's or login's MCP session. */
  @Test
  void sessionBindsBothUserAndPlatformLogin() throws Exception {
    var guard = new McpSessionGuardFilter(Clock.systemUTC(), Duration.ofMinutes(10), 2);
    login(9, "login-a");
    initialize(guard, "mcp-a");
    assertEquals(
        200,
        call(
                guard,
                "POST",
                "mcp-a",
                (req, res) ->
                    assertEquals(
                        Boolean.TRUE, req.getAttribute(Constants.MCP_AUTHENTICATED_REQUEST)))
            .getStatus());
    for (String method : List.of("POST", "GET", "DELETE")) {
      login(10, "login-b");
      assertEquals(
          403, call(guard, method, "mcp-a", (a, b) -> fail("cross user reached MCP")).getStatus());
    }
    login(9, "different-login");
    assertEquals(
        403, call(guard, "POST", "mcp-a", (a, b) -> fail("cross login reached MCP")).getStatus());
    login(9, "login-a");
    assertEquals(200, call(guard, "DELETE", "mcp-a", (a, b) -> {}).getStatus());
    assertEquals(
        404,
        call(guard, "POST", "mcp-a", (a, b) -> fail("deleted session reached MCP")).getStatus());
  }

  /**
   * Bind before publishing the response header, so immediate notification cannot race
   * initialization.
   */
  @Test
  void sessionIsBoundBeforeClientCanObserveHeader() throws Exception {
    var guard = new McpSessionGuardFilter(Clock.systemUTC(), Duration.ofMinutes(10), 1);
    login(9, "login-a");
    var response =
        call(
            guard,
            "POST",
            null,
            (req, res) -> {
              ((jakarta.servlet.http.HttpServletResponse) res).addHeader("Mcp-Session-Id", "mcp-a");
              try {
                assertEquals(200, call(guard, "POST", "mcp-a", (a, b) -> {}).getStatus());
              } catch (Exception e) {
                throw new AssertionError(e);
              }
            });
    assertEquals(200, response.getStatus());
  }

  /** Incomplete/failed initialization releases its reservation and total sessions stay bounded. */
  @Test
  void sessionCapacityIsBoundedAndFailedInitializationReleasesSlot() throws Exception {
    var guard = new McpSessionGuardFilter(Clock.systemUTC(), Duration.ofMinutes(10), 1);
    login(9, "login-a");
    call(
        guard,
        "POST",
        null,
        (a, b) -> ((jakarta.servlet.http.HttpServletResponse) b).setStatus(400));
    initialize(guard, "mcp-a");
    assertEquals(429, call(guard, "POST", null, (a, b) -> fail("over capacity")).getStatus());
    call(guard, "DELETE", "mcp-a", (a, b) -> {});
    initialize(guard, "mcp-b");
  }

  /** Expired or unknown sessions fail closed and no longer consume the owner registry. */
  @Test
  void expiredSessionsCannotBeReplayed() throws Exception {
    var clock = new MutableClock();
    var guard = new McpSessionGuardFilter(clock, Duration.ofSeconds(2), 1);
    login(9, "login-a");
    initialize(guard, "mcp-a");
    clock.now = 3000;
    assertEquals(404, call(guard, "GET", "mcp-a", (a, b) -> fail("expired replay")).getStatus());
    initialize(guard, "mcp-b");
  }

  private static class MutableClock extends Clock {
    long now;

    /**
     * @return deterministic fixture zone
     */
    @Override
    public ZoneId getZone() {
      return ZoneId.of("UTC");
    }

    /**
     * @param zone requested fixture zone @return fixture clock
     */
    @Override
    public Clock withZone(ZoneId zone) {
      return this;
    }

    /**
     * @return fixture instant
     */
    @Override
    public Instant instant() {
      return Instant.ofEpochMilli(now);
    }
  }
}
