package com.twinkle.activiti.config;

import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Isolated alpha adapter using Spring's public caching SPI, without changing third-party engine
 * code.
 */
@Configuration
public class ActivitiCacheConfiguration implements CachingConfigurer {
  private final ObjectProvider<CacheManager> managers;
  private final ListableBeanFactory beans;

  /**
   * Retains lazy cache infrastructure and access to stable reader bean names.
   *
   * @param managers platform cache manager provider
   * @param beans application bean factory
   */
  public ActivitiCacheConfiguration(
      ObjectProvider<CacheManager> managers, ListableBeanFactory beans) {
    this.managers = managers;
    this.beans = beans;
  }

  /**
   * @return reader-aware resolver; other application caches retain their existing names
   */
  @Bean
  @Override
  public CacheResolver cacheResolver() {
    return new ActivitiResourceCacheResolver(managers, beans);
  }
}
