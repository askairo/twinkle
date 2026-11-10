package com.twinkle.platform.starter.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Resolves the current request's public base URL. */
public class ServerConfig {

  /**
   * @return scheme, host, port, and context path of the current request
   */
  public String getUrl() {
    ServletRequestAttributes attributes =
        (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (attributes == null) {
      return "";
    }
    return getDomain(attributes.getRequest());
  }

  /**
   * @param request current HTTP request
   * @return base URL including context path
   */
  public static String getDomain(HttpServletRequest request) {
    StringBuffer url = request.getRequestURL();
    String contextPath = request.getServletContext().getContextPath();
    return url.delete(url.length() - request.getRequestURI().length(), url.length())
        .append(contextPath)
        .toString();
  }
}
