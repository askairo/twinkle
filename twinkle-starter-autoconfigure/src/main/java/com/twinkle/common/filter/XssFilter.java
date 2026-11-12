package com.twinkle.common.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.util.AntPathMatcher;

/**
 * 防止XSS攻击的过滤器。仅依赖 Servlet 与 Spring Ant 路径匹配。
 *
 * @author twinkle
 */
public class XssFilter implements Filter {
  /** 排除链接 */
  public List<String> excludes = new ArrayList<>();

  private final AntPathMatcher pathMatcher = new AntPathMatcher();

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
    String tempExcludes = filterConfig.getInitParameter("excludes");
    if (tempExcludes != null && !tempExcludes.isBlank()) {
      String[] urls = tempExcludes.split(",");
      for (String url : urls) {
        if (url != null && !url.isBlank()) {
          excludes.add(url.trim());
        }
      }
    }
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse resp = (HttpServletResponse) response;
    if (handleExcludeURL(req, resp)) {
      chain.doFilter(request, response);
      return;
    }
    XssHttpServletRequestWrapper xssRequest =
        new XssHttpServletRequestWrapper((HttpServletRequest) request);
    chain.doFilter(xssRequest, response);
  }

  private boolean handleExcludeURL(HttpServletRequest request, HttpServletResponse response) {
    String url = request.getServletPath();
    String method = request.getMethod();
    // GET DELETE 不过滤
    if (method == null || "GET".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method)) {
      return true;
    }
    for (String pattern : excludes) {
      if (pathMatcher.match(pattern, url)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public void destroy() {}
}
