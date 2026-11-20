package com.twinkle.framework.security.handle;

import com.alibaba.fastjson2.JSON;
import com.twinkle.common.core.domain.ExceptionApiResults;
import com.twinkle.common.utils.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * 认证失败处理类 返回未授权（product security assembly；信封来自 ordinary-jar {@link ExceptionApiResults}）。
 *
 * @author twinkle
 */
@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable {
  private static final long serialVersionUID = -8970718410437077606L;

  /**
   * @param request 当前请求 @param response 认证失败响应 @param e 认证异常
   */
  @Override
  public void commence(
      HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
      throws IOException {
    ServletUtils.renderString(
        response, JSON.toJSONString(ExceptionApiResults.unauthorized(request.getRequestURI())));
  }
}
