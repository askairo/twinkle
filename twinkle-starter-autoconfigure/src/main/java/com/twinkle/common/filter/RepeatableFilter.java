package com.twinkle.common.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import org.springframework.http.MediaType;

/**
 * Repeatable 过滤器。缓存 JSON 请求体供后续重复读取。
 *
 * @author twinkle
 */
public class RepeatableFilter implements Filter {
  @Override
  public void init(FilterConfig filterConfig) throws ServletException {}

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    ServletRequest requestWrapper = null;
    if (request instanceof HttpServletRequest httpRequest) {
      String contentType = httpRequest.getContentType();
      if (contentType != null
          && contentType.regionMatches(
              true,
              0,
              MediaType.APPLICATION_JSON_VALUE,
              0,
              MediaType.APPLICATION_JSON_VALUE.length())) {
        requestWrapper = new RepeatedlyRequestWrapper(httpRequest, response);
      }
    }
    if (null == requestWrapper) {
      chain.doFilter(request, response);
    } else {
      chain.doFilter(requestWrapper, response);
    }
  }

  @Override
  public void destroy() {}
}
