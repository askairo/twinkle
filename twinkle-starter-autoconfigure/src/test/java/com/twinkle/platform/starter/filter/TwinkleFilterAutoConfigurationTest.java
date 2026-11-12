package com.twinkle.platform.starter.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.twinkle.common.filter.RepeatableFilter;
import com.twinkle.common.filter.XssFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

/** Proves XSS/repeatable filters stay off until the application opts in. */
class TwinkleFilterAutoConfigurationTest {
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(TwinkleFilterAutoConfiguration.class));

  /** Missing opt-in properties must not register servlet filters. */
  @Test
  void filtersStayInactiveWithoutProperties() {
    runner.run(
        context -> {
          assertThat(context).doesNotHaveBean("xssFilterRegistration");
          assertThat(context).doesNotHaveBean("repeatableFilterRegistration");
        });
  }

  /** Main-site style properties register both filters. */
  @Test
  void filtersRegisterWhenEnabled() {
    runner
        .withPropertyValues(
            "twinkle.xss.enabled=true",
            "twinkle.xss.url-patterns=/system/*",
            "twinkle.filter.repeatable.enabled=true")
        .run(
            context -> {
              assertThat(context).hasBean("xssFilterRegistration");
              assertThat(context).hasBean("repeatableFilterRegistration");
              FilterRegistrationBean<?> xss =
                  context.getBean("xssFilterRegistration", FilterRegistrationBean.class);
              assertThat(xss.getFilter()).isInstanceOf(XssFilter.class);
              FilterRegistrationBean<?> repeatable =
                  context.getBean("repeatableFilterRegistration", FilterRegistrationBean.class);
              assertThat(repeatable.getFilter()).isInstanceOf(RepeatableFilter.class);
            });
  }
}
