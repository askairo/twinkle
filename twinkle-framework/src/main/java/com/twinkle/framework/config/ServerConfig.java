package com.twinkle.framework.config;

import com.twinkle.common.utils.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * 服务相关配置。产品 ordinary framework 持有，不依赖 platform.starter.web。
 *
 * @author twinkle
 */
@Component
public class ServerConfig {
  /**
   * 获取完整的请求路径，包括：域名，端口，上下文访问路径
   *
   * @return 服务地址
   */
  public String getUrl() {
    HttpServletRequest request = ServletUtils.getRequest();
    return getDomain(request);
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
