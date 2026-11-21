package com.twinkle.platform.starter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.twinkle.common.config.TwinkleRedisProperties;
import com.twinkle.common.utils.email.send.EmailUtil;
import com.twinkle.platform.starter.doc.TwinkleSpringdocAutoConfiguration;
import com.twinkle.platform.starter.excel.TwinkleEasyExcelAutoConfiguration;
import com.twinkle.platform.starter.filter.TwinkleFilterAutoConfiguration;
import com.twinkle.platform.starter.mail.TwinkleMailAutoConfiguration;
import com.twinkle.platform.starter.redis.TwinkleRedisCacheAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.data.redis.cache.RedisCacheManager;

/**
 * Proves gray-zone assembly stays off and does not carry system types. DataSource/MyBatis product
 * copies were removed; consumers take those from platform {@code twinkle-starter-mybatis}.
 */
class TwinkleStarterAutoConfigurationTest {
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(
              AutoConfigurations.of(
                  TwinkleRedisCacheAutoConfiguration.class,
                  TwinkleSpringdocAutoConfiguration.class,
                  TwinkleFilterAutoConfiguration.class,
                  TwinkleMailAutoConfiguration.class,
                  TwinkleEasyExcelAutoConfiguration.class));

  /** Missing opt-in properties must not create cache or leftover gray-zone beans. */
  @Test
  void grayZoneConfigurationsStayInactiveWithoutProperties() {
    runner.run(
        context -> {
          assertThat(context).doesNotHaveBean(RedisCacheManager.class);
          assertThat(context).doesNotHaveBean(TwinkleSpringdocAutoConfiguration.class);
          assertThat(context).doesNotHaveBean(FilterRegistrationBean.class);
          assertThat(context).doesNotHaveBean(EmailUtil.class);
          assertThat(context).doesNotHaveBean(TwinkleEasyExcelAutoConfiguration.class);
        });
  }

  /** Activiti packages and nullable engine caches are not starter defaults. */
  @Test
  void redisAllowListDoesNotDefaultToTheMainSiteWorkflowTypes() {
    TwinkleRedisProperties properties = new TwinkleRedisProperties();
    assertTrue(properties.getCache().getAllowedSubtypes().isEmpty());
    assertTrue(properties.getCache().getNullableCacheNames().isEmpty());
    assertTrue(properties.getTemplate().getAutoTypePrefixes().isEmpty());
  }

  /** Product leftover autoconfigure no longer ships DataSource/MyBatis assemblies. */
  @Test
  void productCopiesOfDataAccessAssembliesAreGone() {
    assertThrows(
        ClassNotFoundException.class,
        () ->
            Class.forName(
                "com.twinkle.platform.starter.datasource.TwinkleDataSourceAutoConfiguration"));
    assertThrows(
        ClassNotFoundException.class,
        () -> Class.forName("com.twinkle.platform.starter.mybatis.TwinkleMybatisAutoConfiguration"));
    assertThrows(
        ClassNotFoundException.class,
        () -> Class.forName("com.twinkle.framework.datasource.DynamicDataSource"));
  }

  /** The autoconfigure jar must not see system entities or services. */
  @Test
  void systemTypesAreNotOnTheStarterClasspath() {
    assertThrows(
        ClassNotFoundException.class,
        () -> Class.forName("com.twinkle.common.core.domain.entity.SysUser"));
    assertThrows(
        ClassNotFoundException.class,
        () -> Class.forName("com.twinkle.system.service.ISysUserService"));
    assertThrows(
        ClassNotFoundException.class,
        () -> Class.forName("com.twinkle.framework.web.service.UserDetailsServiceImpl"));
  }
}
