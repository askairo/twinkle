package com.twinkle.platform.starter.datasource;

import static org.assertj.core.api.Assertions.assertThat;

import com.alibaba.druid.spring.boot4.autoconfigure.DruidDataSourceAutoConfigure;
import com.twinkle.framework.datasource.DynamicDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/**
 * The dynamic source must win over Druid Boot4 auto-config when only {@code
 * spring.datasource.druid.master} is set.
 */
class TwinkleDataSourceAutoConfigurationTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(
              AutoConfigurations.of(
                  TwinkleDataSourceAutoConfiguration.class, DruidDataSourceAutoConfigure.class))
          .withPropertyValues(
              "twinkle.datasource.enabled=true",
              "spring.datasource.type=com.alibaba.druid.pool.DruidDataSource",
              "spring.datasource.druid.master.url=jdbc:h2:mem:twinkle-starter;DB_CLOSE_DELAY=-1;MODE=MySQL",
              "spring.datasource.druid.master.username=sa",
              "spring.datasource.druid.master.password=",
              "spring.datasource.druid.master.driverClassName=org.h2.Driver",
              "spring.datasource.druid.slave.enabled=false",
              "spring.datasource.druid.initialSize=0",
              "spring.datasource.druid.minIdle=0",
              "spring.datasource.druid.maxActive=2",
              "spring.datasource.druid.maxWait=1000",
              "spring.datasource.druid.connectTimeout=1000",
              "spring.datasource.druid.socketTimeout=1000",
              "spring.datasource.druid.timeBetweenEvictionRunsMillis=60000",
              "spring.datasource.druid.minEvictableIdleTimeMillis=300000",
              "spring.datasource.druid.maxEvictableIdleTimeMillis=900000",
              "spring.datasource.druid.validationQuery=SELECT 1",
              "spring.datasource.druid.testWhileIdle=false",
              "spring.datasource.druid.testOnBorrow=false",
              "spring.datasource.druid.testOnReturn=false");

  /**
   * A consumer that never sets {@code spring.datasource.url} must still refresh, and Druid must not
   * add its own {@code dataSource} bean beside the starter routing source.
   */
  @Test
  void dynamicSourceStartsWithoutSpringDatasourceUrl() {
    runner.run(
        context -> {
          assertThat(context).hasNotFailed();
          assertThat(context).hasSingleBean(DynamicDataSource.class);
          assertThat(context).hasBean("masterDataSource");
          assertThat(context).hasBean("dynamicDataSource");
          assertThat(context).doesNotHaveBean("dataSource");
        });
  }
}
