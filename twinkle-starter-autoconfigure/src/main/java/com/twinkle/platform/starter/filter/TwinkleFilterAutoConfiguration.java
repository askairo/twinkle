package com.twinkle.platform.starter.filter;

import com.twinkle.common.filter.RepeatableFilter;
import com.twinkle.common.filter.XssFilter;
import jakarta.servlet.DispatcherType;
import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.util.StringUtils;

/**
 * 注册 XSS 与可重复读请求体过滤器。默认关闭；主站通过 {@code twinkle.xss.enabled} / {@code
 * twinkle.filter.repeatable.enabled} 打开。
 */
@AutoConfiguration
@EnableConfigurationProperties(TwinkleXssProperties.class)
public class TwinkleFilterAutoConfiguration {

  /**
   * @param properties XSS 路径配置
   * @return XSS 过滤器注册
   */
  @Bean
  @ConditionalOnProperty(prefix = "twinkle.xss", name = "enabled", havingValue = "true")
  public FilterRegistrationBean<XssFilter> xssFilterRegistration(TwinkleXssProperties properties) {
    FilterRegistrationBean<XssFilter> registration = new FilterRegistrationBean<>();
    registration.setDispatcherTypes(DispatcherType.REQUEST);
    registration.setFilter(new XssFilter());
    String patterns = properties.getUrlPatterns();
    if (StringUtils.hasText(patterns)) {
      for (String pattern : patterns.split(",")) {
        if (StringUtils.hasText(pattern)) {
          registration.addUrlPatterns(pattern.trim());
        }
      }
    } else {
      registration.addUrlPatterns("/*");
    }
    registration.setName("xssFilter");
    registration.setOrder(FilterRegistrationBean.HIGHEST_PRECEDENCE);
    Map<String, String> initParameters = new HashMap<>();
    initParameters.put(
        "excludes", properties.getExcludes() == null ? "" : properties.getExcludes());
    registration.setInitParameters(initParameters);
    return registration;
  }

  /**
   * @return 可重复读 JSON 请求体过滤器
   */
  @Bean
  @ConditionalOnProperty(
      prefix = "twinkle.filter.repeatable",
      name = "enabled",
      havingValue = "true")
  public FilterRegistrationBean<RepeatableFilter> repeatableFilterRegistration() {
    FilterRegistrationBean<RepeatableFilter> registration = new FilterRegistrationBean<>();
    registration.setFilter(new RepeatableFilter());
    registration.addUrlPatterns("/*");
    registration.setName("repeatableFilter");
    registration.setOrder(FilterRegistrationBean.LOWEST_PRECEDENCE);
    return registration;
  }
}
