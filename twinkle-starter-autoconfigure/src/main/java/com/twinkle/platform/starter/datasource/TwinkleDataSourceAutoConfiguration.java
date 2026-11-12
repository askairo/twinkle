package com.twinkle.platform.starter.datasource;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot4.autoconfigure.DruidDataSourceAutoConfigure;
import com.alibaba.druid.spring.boot4.autoconfigure.DruidDataSourceBuilder;
import com.alibaba.druid.spring.boot4.autoconfigure.properties.DruidStatProperties;
import com.alibaba.druid.util.Utils;
import com.twinkle.common.enums.DataSourceType;
import com.twinkle.framework.aspectj.DataSourceAspect;
import com.twinkle.framework.config.properties.DruidProperties;
import com.twinkle.framework.datasource.DynamicDataSource;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Dynamic Druid sources. Off unless {@code twinkle.datasource.enabled=true}. This configuration
 * does not scan mapper packages.
 *
 * <p>Runs before {@link DruidDataSourceAutoConfigure}. That auto-configuration creates a bean named
 * {@code dataSource} unless a {@link javax.sql.DataSource} already exists, and it reads {@code
 * spring.datasource.url}. The scaffold only sets {@code spring.datasource.druid.master}. Ordering
 * lets its {@code ConditionalOnMissingBean} back off. Consumers do not exclude it.
 */
@AutoConfiguration(before = DruidDataSourceAutoConfigure.class)
@ConditionalOnClass(DruidDataSource.class)
@ConditionalOnProperty(prefix = "twinkle.datasource", name = "enabled", havingValue = "true")
public class TwinkleDataSourceAutoConfiguration {

  /**
   * @param druidProperties pool settings
   * @return master Druid source
   */
  @Bean
  @ConfigurationProperties("spring.datasource.druid.master")
  public DataSource masterDataSource(DruidProperties druidProperties) {
    DruidDataSource dataSource = DruidDataSourceBuilder.create().build();
    return druidProperties.dataSource(dataSource);
  }

  /**
   * @param druidProperties pool settings
   * @return optional slave source
   */
  @Bean
  @ConfigurationProperties("spring.datasource.druid.slave")
  @ConditionalOnProperty(
      prefix = "spring.datasource.druid.slave",
      name = "enabled",
      havingValue = "true")
  public DataSource slaveDataSource(DruidProperties druidProperties) {
    DruidDataSource dataSource = DruidDataSourceBuilder.create().build();
    return druidProperties.dataSource(dataSource);
  }

  /**
   * @return pool property binder
   */
  @Bean
  public DruidProperties druidProperties() {
    return new DruidProperties();
  }

  /**
   * @return aspect that honors {@code @DataSource}; absent when this auto-configuration is off
   */
  @Bean
  public DataSourceAspect dataSourceAspect() {
    return new DataSourceAspect();
  }

  /**
   * @param masterDataSource required master
   * @param applicationContext used to attach the slave only when that bean exists
   * @return routing source
   */
  @Bean(name = "dynamicDataSource")
  @Primary
  public DynamicDataSource dataSource(
      DataSource masterDataSource, ApplicationContext applicationContext) {
    Map<Object, Object> targetDataSources = new HashMap<>();
    targetDataSources.put(DataSourceType.MASTER.name(), masterDataSource);
    if (applicationContext.containsBean("slaveDataSource")) {
      targetDataSources.put(
          DataSourceType.SLAVE.name(),
          applicationContext.getBean("slaveDataSource", DataSource.class));
    }
    return new DynamicDataSource(masterDataSource, targetDataSources);
  }

  /**
   * Removes the Druid console banner when the stat view is enabled.
   *
   * @param properties Druid stat view settings
   * @return filter registration
   */
  @Bean
  @SuppressWarnings({"rawtypes", "unchecked"})
  @ConditionalOnProperty(
      name = "spring.datasource.druid.statViewServlet.enabled",
      havingValue = "true")
  public FilterRegistrationBean removeDruidFilterRegistrationBean(DruidStatProperties properties) {
    DruidStatProperties.StatViewServlet config = properties.getStatViewServlet();
    String pattern = config.getUrlPattern() != null ? config.getUrlPattern() : "/druid/*";
    String commonJsPattern = pattern.replaceAll("\\*", "js/common.js");
    final String filePath = "support/http/resources/js/common.js";
    Filter filter =
        new Filter() {
          @Override
          public void init(jakarta.servlet.FilterConfig filterConfig) throws ServletException {}

          @Override
          public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
              throws IOException, ServletException {
            chain.doFilter(request, response);
            response.resetBuffer();
            String text = Utils.readFromResource(filePath);
            text = text.replaceAll("<a.*?banner\"></a><br/>", "");
            text = text.replaceAll("powered.*?shrek.wang</a>", "");
            response.getWriter().write(text);
          }

          @Override
          public void destroy() {}
        };
    FilterRegistrationBean registrationBean = new FilterRegistrationBean();
    registrationBean.setFilter(filter);
    registrationBean.addUrlPatterns(commonJsPattern);
    return registrationBean;
  }
}
