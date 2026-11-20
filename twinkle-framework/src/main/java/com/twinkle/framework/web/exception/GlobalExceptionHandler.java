package com.twinkle.framework.web.exception;

import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.domain.ExceptionApiResults;
import com.twinkle.common.exception.DemoModeException;
import com.twinkle.common.exception.ServiceException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Product Spring MVC assembly for global exceptions.
 *
 * <p>ApiResult envelopes are built via ordinary-jar {@link ExceptionApiResults}; this advice stays
 * out of the platform aggregate starter.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @Autowired(required = false)
  private List<AsyncDisconnectHandler> asyncDisconnectHandlers = List.of();

  /**
   * @param e 权限异常 @param request 当前请求 @return 原403业务码响应
   */
  @ExceptionHandler(AccessDeniedException.class)
  public ApiResult<Void> handleAccessDeniedException(
      AccessDeniedException e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求地址'{}',权限校验失败'{}'", requestURI, e.getMessage());
    return ExceptionApiResults.accessDenied();
  }

  /**
   * @param e 请求方法异常 @param request 当前请求 @return 原错误码响应
   */
  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ApiResult<Void> handleHttpRequestMethodNotSupported(
      HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求地址'{}',不支持'{}'请求", requestURI, e.getMethod());
    return ExceptionApiResults.transportError(e.getMessage());
  }

  /**
   * @param e 业务异常 @param request 当前请求 @return 保持业务码与消息的响应
   */
  @ExceptionHandler(ServiceException.class)
  public ApiResult<Void> handleServiceException(ServiceException e, HttpServletRequest request) {
    log.error(e.getMessage(), e);
    return ExceptionApiResults.serviceException(e);
  }

  /**
   * @param e 缺少路径变量异常 @param request 当前请求 @return 原参数错误响应
   */
  @ExceptionHandler(MissingPathVariableException.class)
  public ApiResult<Void> handleMissingPathVariableException(
      MissingPathVariableException e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求路径中缺少必需的路径变量'{}',发生系统异常.", requestURI, e);
    return ExceptionApiResults.missingPathVariable(e.getVariableName());
  }

  /**
   * @param e 参数类型异常 @param request 当前请求 @return 原参数错误响应
   */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ApiResult<Void> handleMethodArgumentTypeMismatchException(
      MethodArgumentTypeMismatchException e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求参数类型不匹配'{}',发生系统异常.", requestURI, e);
    return ExceptionApiResults.argumentTypeMismatch(
        e.getName(), e.getRequiredType().getName(), e.getValue());
  }

  /**
   * Streamable response already closed: delegate to application disconnect handlers.
   *
   * @param e 异步响应异常 @param request 当前请求
   */
  @ExceptionHandler(AsyncRequestNotUsableException.class)
  public void handleAsyncRequestNotUsableException(
      AsyncRequestNotUsableException e, HttpServletRequest request) {
    for (AsyncDisconnectHandler handler : asyncDisconnectHandlers) {
      if (handler.handle(e, request)) {
        return;
      }
    }
    // Default quiet path for MCP disconnect when no app handler is registered (unit tests /
    // minimal boots). Applications can replace via AsyncDisconnectHandler beans.
    if ("/mcp".equals(request.getRequestURI())) {
      log.debug(
          "request '{}' async channel already closed: {}", request.getRequestURI(), e.getMessage());
      return;
    }
    log.error("request '{}' async response failed.", request.getRequestURI(), e);
  }

  /**
   * 内部堆栈仅写服务端日志，不返回数据库或实现细节。
   *
   * @param e 未预期异常 @param request 当前请求 @return 可行动的通用失败信息
   */
  @ExceptionHandler(RuntimeException.class)
  public ApiResult<Void> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求地址'{}',发生未知异常.", requestURI, e);
    return ExceptionApiResults.unexpectedRuntime();
  }

  /**
   * @param e 系统异常 @param request 当前请求 @return 不暴露内部实现的原错误响应
   */
  @ExceptionHandler(Exception.class)
  public ApiResult<Void> handleException(Exception e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求地址'{}',发生系统异常.", requestURI, e);
    return ExceptionApiResults.unexpectedException();
  }

  /**
   * @param e 绑定校验异常 @return 原字段校验消息
   */
  @ExceptionHandler(BindException.class)
  public ApiResult<Void> handleBindException(BindException e) {
    log.error(e.getMessage(), e);
    String message = e.getAllErrors().get(0).getDefaultMessage();
    return ExceptionApiResults.validationError(message);
  }

  /**
   * @param e 参数校验异常 @return 原字段校验消息
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ApiResult<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
    log.error(e.getMessage(), e);
    String message = e.getBindingResult().getFieldError().getDefaultMessage();
    return ExceptionApiResults.validationError(message);
  }

  /**
   * @param e 演示模式限制异常 @return 原错误码与消息
   */
  @ExceptionHandler(DemoModeException.class)
  public ApiResult<Void> handleDemoModeException(DemoModeException e) {
    return ExceptionApiResults.demoMode();
  }
}
