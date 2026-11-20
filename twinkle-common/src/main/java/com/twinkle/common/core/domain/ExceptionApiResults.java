package com.twinkle.common.core.domain;

import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.text.Convert;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.html.EscapeUtil;

/**
 * Ordinary-jar ApiResult builders for known exception outcomes.
 *
 * <p>Lives on the product residual {@code com.twinkle:twinkle-common} (compile-types
 * minimal-clean-boundary default) so the response model stays free of Spring MVC assembly. The
 * {@code @RestControllerAdvice} handler remains product framework assembly and must not be packed
 * into the platform aggregate starter.
 */
public final class ExceptionApiResults {
  private ExceptionApiResults() {}

  /**
   * @return fixed 403 envelope used by the global access-denied handler
   */
  public static ApiResult<Void> accessDenied() {
    return ApiResult.error(HttpStatus.FORBIDDEN, "没有权限，请联系管理员授权");
  }

  /**
   * @param message unsupported-method or other transport message
   * @return error envelope preserving the message
   */
  public static ApiResult<Void> transportError(String message) {
    return ApiResult.error(message);
  }

  /**
   * @param exception business exception carrying optional code
   * @return envelope that keeps the business code when present
   */
  public static ApiResult<Void> serviceException(ServiceException exception) {
    Integer code = exception.getCode();
    return StringUtils.isNotNull(code)
        ? ApiResult.error(code, exception.getMessage())
        : ApiResult.error(exception.getMessage());
  }

  /**
   * @param variableName missing path variable name
   * @return parameter-error envelope
   */
  public static ApiResult<Void> missingPathVariable(String variableName) {
    return ApiResult.error(String.format("请求路径中缺少必需的路径变量[%s]", variableName));
  }

  /**
   * @param parameterName request parameter name
   * @param requiredTypeName expected Java type name
   * @param rawValue untrusted input value (sanitized before embed)
   * @return parameter-error envelope
   */
  public static ApiResult<Void> argumentTypeMismatch(
      String parameterName, String requiredTypeName, Object rawValue) {
    String value = Convert.toStr(rawValue);
    if (StringUtils.isNotEmpty(value)) {
      value = EscapeUtil.clean(value);
    }
    return ApiResult.error(
        String.format(
            "请求参数类型不匹配，参数[%s]要求类型为：'%s'，但输入值为：'%s'", parameterName, requiredTypeName, value));
  }

  /**
   * @return sanitized generic runtime failure (no internal detail)
   */
  public static ApiResult<Void> unexpectedRuntime() {
    return ApiResult.error("系统暂时无法完成操作，请稍后重试或联系管理员。");
  }

  /**
   * @return sanitized generic failure
   */
  public static ApiResult<Void> unexpectedException() {
    return ApiResult.error("操作失败");
  }

  /**
   * @param message first binding / field validation message
   * @return validation-error envelope
   */
  public static ApiResult<Void> validationError(String message) {
    return ApiResult.error(message);
  }

  /**
   * @return demo-mode rejection envelope
   */
  public static ApiResult<Void> demoMode() {
    return ApiResult.error("演示模式，不允许操作");
  }

  /**
   * @param requestUri request path shown in the auth-failure message
   * @return HTTP-200 / business-401 envelope used by AuthenticationEntryPoint
   */
  public static ApiResult<Void> unauthorized(String requestUri) {
    String msg = StringUtils.format("请求访问：{}，认证失败，无法访问系统资源", requestUri);
    return ApiResult.error(HttpStatus.UNAUTHORIZED, msg);
  }
}
