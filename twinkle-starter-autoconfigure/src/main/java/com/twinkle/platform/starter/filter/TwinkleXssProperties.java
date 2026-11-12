package com.twinkle.platform.starter.filter;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** XSS 过滤器开关与路径配置；默认关闭，由主站显式打开。 */
@ConfigurationProperties(prefix = "twinkle.xss")
public class TwinkleXssProperties {
  /** 是否注册 XSS 过滤器。 */
  private boolean enabled = false;

  /** 逗号分隔的 Ant 排除路径。 */
  private String excludes = "";

  /** 逗号分隔的 URL 匹配模式。 */
  private String urlPatterns = "/*";

  /**
   * @return 是否启用
   */
  public boolean isEnabled() {
    return enabled;
  }

  /**
   * @param enabled 是否启用
   */
  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  /**
   * @return 排除路径
   */
  public String getExcludes() {
    return excludes;
  }

  /**
   * @param excludes 排除路径
   */
  public void setExcludes(String excludes) {
    this.excludes = excludes;
  }

  /**
   * @return URL 模式
   */
  public String getUrlPatterns() {
    return urlPatterns;
  }

  /**
   * @param urlPatterns URL 模式
   */
  public void setUrlPatterns(String urlPatterns) {
    this.urlPatterns = urlPatterns;
  }
}
