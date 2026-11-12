package com.twinkle.platform.starter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.twinkle.common.config.TwinkleRedisProperties;
import com.twinkle.common.utils.email.send.EmailUtil;
import com.twinkle.framework.datasource.DynamicDataSource;
import com.twinkle.platform.starter.datasource.TwinkleDataSourceAutoConfiguration;
import com.twinkle.platform.starter.doc.TwinkleSpringdocAutoConfiguration;
import com.twinkle.platform.starter.excel.TwinkleEasyExcelAutoConfiguration;
import com.twinkle.platform.starter.filter.TwinkleFilterAutoConfiguration;
import com.twinkle.platform.starter.mail.TwinkleMailAutoConfiguration;
import com.twinkle.platform.starter.mybatis.TwinkleMybatisAutoConfiguration;
import com.twinkle.platform.starter.redis.TwinkleRedisCacheAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.data.redis.cache.RedisCacheManager;

/** Proves gray-zone assembly stays off and does not carry system types or a mapper scan. */
class TwinkleStarterAutoConfigurationTest {
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(
              AutoConfigurations.of(
                  TwinkleRedisCacheAutoConfiguration.class,
                  TwinkleDataSourceAutoConfiguration.class,
                  TwinkleMybatisAutoConfiguration.class,
                  TwinkleSpringdocAutoConfiguration.class,
                  TwinkleFilterAutoConfiguration.class,
                  TwinkleMailAutoConfiguration.class,
                  TwinkleEasyExcelAutoConfiguration.class));

  /** Missing opt-in properties must not create cache, datasource, or mybatis beans. */
  @Test
  void grayZoneConfigurationsStayInactiveWithoutProperties() {
    runner.run(
        context -> {
          assertThat(context).doesNotHaveBean(RedisCacheManager.class);
          assertThat(context).doesNotHaveBean(DynamicDataSource.class);
          assertThat(context).doesNotHaveBean("mybatisPlusInterceptor");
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

  /** Mapper scanning is not declared by the migrated data-access configurations. */
  @Test
  void dataAccessConfigurationsDoNotScanMappers() {
    assertNull(TwinkleDataSourceAutoConfiguration.class.getAnnotation(MapperScan.class));
    assertNull(TwinkleMybatisAutoConfiguration.class.getAnnotation(MapperScan.class));
    assertNull(TwinkleRedisCacheAutoConfiguration.class.getAnnotation(MapperScan.class));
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
