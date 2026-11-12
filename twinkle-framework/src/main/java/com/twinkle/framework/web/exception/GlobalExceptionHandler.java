package com.twinkle.framework.web.exception;

import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.text.Convert;
import com.twinkle.common.exception.DemoModeException;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.html.EscapeUtil;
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

/** 全局异常处理；响应类型收敛不改变既有HTTP与业务状态映射。异步断连委托 {@link AsyncDisconnectHandler}。 */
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
    return ApiResult.error(HttpStatus.FORBIDDEN, "没有权限，请联系管理员授权");
  }

  /**
   * @param e 请求方法异常 @param request 当前请求 @return 原错误码响应
   */
  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ApiResult<Void> handleHttpRequestMethodNotSupported(
      HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求地址'{}',不支持'{}'请求", requestURI, e.getMethod());
    return ApiResult.error(e.getMessage());
  }

  /**
   * @param e 业务异常 @param request 当前请求 @return 保持业务码与消息的响应
   */
  @ExceptionHandler(ServiceException.class)
  public ApiResult<Void> handleServiceException(ServiceException e, HttpServletRequest request) {
    log.error(e.getMessage(), e);
    Integer code = e.getCode();
    return StringUtils.isNotNull(code)
        ? ApiResult.error(code, e.getMessage())
        : ApiResult.error(e.getMessage());
  }

  /**
   * @param e 缺少路径变量异常 @param request 当前请求 @return 原参数错误响应
   */
  @ExceptionHandler(MissingPathVariableException.class)
  public ApiResult<Void> handleMissingPathVariableException(
      MissingPathVariableException e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求路径中缺少必需的路径变量'{}',发生系统异常.", requestURI, e);
    return ApiResult.error(String.format("请求路径中缺少必需的路径变量[%s]", e.getVariableName()));
  }

  /**
   * @param e 参数类型异常 @param request 当前请求 @return 原参数错误响应
   */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ApiResult<Void> handleMethodArgumentTypeMismatchException(
      MethodArgumentTypeMismatchException e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    String value = Convert.toStr(e.getValue());
    if (StringUtils.isNotEmpty(value)) {
      value = EscapeUtil.clean(value);
    }
    log.error("请求参数类型不匹配'{}',发生系统异常.", requestURI, e);
    return ApiResult.error(
        String.format(
            "请求参数类型不匹配，参数[%s]要求类型为：'%s'，但输入值为：'%s'",
            e.getName(), e.getRequiredType().getName(), value));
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
    return ApiResult.error("系统暂时无法完成操作，请稍后重试或联系管理员。");
  }

  /**
   * @param e 系统异常 @param request 当前请求 @return 不暴露内部实现的原错误响应
   */
  @ExceptionHandler(Exception.class)
  public ApiResult<Void> handleException(Exception e, HttpServletRequest request) {
    String requestURI = request.getRequestURI();
    log.error("请求地址'{}',发生系统异常.", requestURI, e);
    return ApiResult.error("操作失败");
  }

  /**
   * @param e 绑定校验异常 @return 原字段校验消息
   */
  @ExceptionHandler(BindException.class)
  public ApiResult<Void> handleBindException(BindException e) {
    log.error(e.getMessage(), e);
    String message = e.getAllErrors().get(0).getDefaultMessage();
    return ApiResult.error(message);
  }

  /**
   * @param e 参数校验异常 @return 原字段校验消息
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ApiResult<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
    log.error(e.getMessage(), e);
    String message = e.getBindingResult().getFieldError().getDefaultMessage();
    return ApiResult.error(message);
  }

  /**
   * @param e 演示模式限制异常 @return 原错误码与消息
   */
  @ExceptionHandler(DemoModeException.class)
  public ApiResult<Void> handleDemoModeException(DemoModeException e) {
    return ApiResult.error("演示模式，不允许操作");
  }
}
