package com.twinkle.framework.web.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

/** 异步响应已关闭时的处理策略（如 MCP 断连）。全局异常处理器委托此 SPI，避免把业务路径写死在可迁移层。 */
public interface AsyncDisconnectHandler {

  /**
   * @param e 异步不可用异常
   * @param request 当前请求
   * @return true 表示已处理且无需再写统一错误体
   */
  boolean handle(AsyncRequestNotUsableException e, HttpServletRequest request);
}
