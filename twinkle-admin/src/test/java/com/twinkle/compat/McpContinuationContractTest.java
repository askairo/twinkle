package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.common.constant.Constants;
import com.twinkle.framework.config.SecurityConfig;
import jakarta.servlet.DispatcherType;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * Continuations may complete only an already authenticated server request, not bypass initial JWT
 * checks.
 */
class McpContinuationContractTest {
  /** A normal REQUEST is never admitted based on an attribute, and HTTP headers cannot forge it. */
  @Test
  void initialRequestAndClientHeaderNeverBypassAuthentication() {
    var request = new MockHttpServletRequest("POST", "/mcp");
    request.addHeader(Constants.MCP_AUTHENTICATED_REQUEST, "true");
    assertFalse(SecurityConfig.isAuthenticatedMcpContinuation(request));
    request.setDispatcherType(DispatcherType.ASYNC);
    assertFalse(SecurityConfig.isAuthenticatedMcpContinuation(request));
    request.setAttribute(Constants.MCP_AUTHENTICATED_REQUEST, Boolean.TRUE);
    request.setDispatcherType(DispatcherType.REQUEST);
    assertFalse(SecurityConfig.isAuthenticatedMcpContinuation(request));
  }

  /** Only same-path ASYNC/ERROR with the typed server proof can finish a stream. */
  @Test
  void admitsOnlyProvenMcpContinuations() {
    var request = new MockHttpServletRequest("POST", "/mcp");
    request.setAttribute(Constants.MCP_AUTHENTICATED_REQUEST, Boolean.TRUE);
    for (var dispatch : new DispatcherType[] {DispatcherType.ASYNC, DispatcherType.ERROR}) {
      request.setDispatcherType(dispatch);
      assertTrue(SecurityConfig.isAuthenticatedMcpContinuation(request));
    }
    request.setRequestURI("/system/user/list");
    assertFalse(SecurityConfig.isAuthenticatedMcpContinuation(request));
  }

  /** Even an internal textual true value is insufficient; the marker is a server-side boolean. */
  @Test
  void rejectsWrongMarkerTypeAndMissingProof() {
    var request = new MockHttpServletRequest("POST", "/mcp");
    request.setDispatcherType(DispatcherType.ERROR);
    assertFalse(SecurityConfig.isAuthenticatedMcpContinuation(request));
    request.setAttribute(Constants.MCP_AUTHENTICATED_REQUEST, "true");
    assertFalse(SecurityConfig.isAuthenticatedMcpContinuation(request));
  }
}
