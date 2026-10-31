package com.twinkle.mcp.security;

import com.twinkle.common.constant.Constants;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.filter.OncePerRequestFilter;

/** Streamable会话绑定本次HTTP登录主体和登录会话，防止跨用户复用SSE响应/删除/重放通道。 */
public final class McpSessionGuardFilter extends OncePerRequestFilter {
  private static final String SESSION_HEADER = "Mcp-Session-Id";
  private final Map<String, Owner> owners = new HashMap<>();
  private final Clock clock;
  private final long ttlMillis;
  private final int capacity;
  private int initializing;

  /**
   * @param clock 用于空闲超时的时钟
   * @param idleTimeout 请求空闲上限，与传输层一致
   * @param capacity 会话最大数量，与传输层一致
   */
  public McpSessionGuardFilter(Clock clock, Duration idleTimeout, int capacity) {
    this.clock = clock;
    this.ttlMillis = idleTimeout.toMillis();
    this.capacity = capacity;
  }

  /**
   * @param request Servlet请求
   * @return 只处理固定的MCP端点，不影响普通REST接口
   */
  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return !(request.getContextPath() + "/mcp").equals(request.getRequestURI());
  }

  /**
   * @param request 已通过平台JWT过滤器的请求
   * @param response 响应
   * @param chain 后续MCP传输层
   * @throws ServletException 下游Servlet失败
   * @throws IOException 连接写入失败
   */
  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    final Long userId;
    final String loginSession;
    try {
      var caller = SecurityUtils.requireLoginUser();
      userId = caller.getUserId();
      loginSession = caller.getToken();
      if (loginSession == null || loginSession.isBlank()) {
        response.sendError(401);
        return;
      }
    } catch (ServiceException e) {
      response.sendError(401);
      return;
    }
    String session = request.getHeader(SESSION_HEADER);
    boolean initialize = session == null && "POST".equals(request.getMethod());
    synchronized (owners) {
      long now = clock.millis();
      owners.entrySet().removeIf(entry -> now - entry.getValue().touched() >= ttlMillis);
      if (session != null) {
        Owner owner = owners.get(session);
        if (owner == null) {
          response.sendError(404);
          return;
        }
        if (!owner.userId().equals(userId) || !owner.loginSession().equals(loginSession)) {
          response.sendError(403);
          return;
        }
        owners.put(session, new Owner(userId, loginSession, now));
      } else if (initialize) {
        if (owners.size() + initializing >= capacity) {
          response.sendError(429);
          return;
        }
        initializing++;
      }
    }
    request.setAttribute(Constants.MCP_AUTHENTICATED_REQUEST, Boolean.TRUE);
    boolean[] reservationReleased = {false};
    HttpServletResponse output =
        initialize
            ? new HttpServletResponseWrapper(response) {
              /**
               * @param name 响应头名称
               * @param value 传输层生成的会话ID；在发给客户端之前绑定，避免立即回调的竞态
               */
              private void bind(String name, String value) {
                if (SESSION_HEADER.equalsIgnoreCase(name) && value != null && !value.isBlank())
                  synchronized (owners) {
                    if (!reservationReleased[0]) {
                      owners.put(value, new Owner(userId, loginSession, clock.millis()));
                      initializing--;
                      reservationReleased[0] = true;
                    }
                  }
              }

              /**
               * @param name 响应头名称 @param value 响应头值
               */
              @Override
              public void setHeader(String name, String value) {
                bind(name, value);
                super.setHeader(name, value);
              }

              /**
               * @param name 响应头名称 @param value 响应头值
               */
              @Override
              public void addHeader(String name, String value) {
                bind(name, value);
                super.addHeader(name, value);
              }
            }
            : response;
    try {
      chain.doFilter(request, output);
    } finally {
      synchronized (owners) {
        if (initialize && !reservationReleased[0]) {
          initializing--;
        }
        if (session != null
            && "DELETE".equals(request.getMethod())
            && response.getStatus() >= 200
            && response.getStatus() < 300) {
          owners.remove(session);
        }
      }
    }
  }

  /** 仅存放服务端登录会话UUID，不存储原始JWT或口令，不对外输出。 */
  private record Owner(Long userId, String loginSession, long touched) {}
}
