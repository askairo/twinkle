package com.twinkle.mcp.security;

import com.twinkle.common.constant.Constants;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Product MCP continuation matcher: only an already authenticated server request may finish an SSE
 * response. HTTP headers cannot forge the server-side boolean attribute.
 */
public final class McpAuthenticatedContinuation {
  private McpAuthenticatedContinuation() {}

  /**
   * @param request current dispatch; same-named HTTP headers cannot substitute for the server
   *     attribute
   * @return whether this is a proven ASYNC/ERROR continuation of a protected {@code /mcp} request
   */
  public static boolean matches(HttpServletRequest request) {
    return (request.getContextPath() + "/mcp").equals(request.getRequestURI())
        && (request.getDispatcherType() == DispatcherType.ASYNC
            || request.getDispatcherType() == DispatcherType.ERROR)
        && Boolean.TRUE.equals(request.getAttribute(Constants.MCP_AUTHENTICATED_REQUEST));
  }
}
