package com.twinkle.config;

import com.twinkle.framework.web.exception.AsyncDisconnectHandler;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

/** 主站 MCP 断连策略：不向已关闭通道写统一错误体。 */
@Component
public class McpAsyncDisconnectHandler implements AsyncDisconnectHandler {
  private static final Logger log = LoggerFactory.getLogger(McpAsyncDisconnectHandler.class);

  /**
   * @param e 异步异常
   * @param request 当前请求
   * @return 是否已处理
   */
  @Override
  public boolean handle(AsyncRequestNotUsableException e, HttpServletRequest request) {
    if ("/mcp".equals(request.getRequestURI())) {
      log.debug(
          "request '{}' async channel already closed: {}", request.getRequestURI(), e.getMessage());
      return true;
    }
    return false;
  }
}
