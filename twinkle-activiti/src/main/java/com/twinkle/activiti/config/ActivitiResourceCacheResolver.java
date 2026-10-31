package com.twinkle.activiti.config;

import java.util.ArrayList;
import java.util.Collection;
import org.activiti.spring.resources.DeploymentResourceLoader;
import org.activiti.spring.resources.ResourceReader;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.interceptor.CacheOperationInvocationContext;
import org.springframework.cache.interceptor.CacheResolver;

/** Separates Activiti's shared deployment-resource cache by its stable, named resource reader. */
public final class ActivitiResourceCacheResolver implements CacheResolver {
  private static final String DEPLOYMENT_CACHE = "deploymentResourcesById";
  private final ObjectProvider<CacheManager> managers;
  private final ListableBeanFactory beans;

  /**
   * Defers the cache manager until invocation to avoid early caching-infrastructure cycles.
   *
   * @param managers lazy platform cache manager
   * @param beans factory containing the engine's named resource readers
   */
  public ActivitiResourceCacheResolver(
      ObjectProvider<CacheManager> managers, ListableBeanFactory beans) {
    this.managers = managers;
    this.beans = beans;
  }

  /**
   * Keeps ordinary cache names unchanged and partitions only the upstream generic resource loader.
   *
   * @param context intercepted cache operation and its actual resource reader
   * @return resolved caches, retaining the platform's serializer, TTL and null policy
   */
  @Override
  public Collection<? extends Cache> resolveCaches(CacheOperationInvocationContext<?> context) {
    Collection<Cache> resolved = new ArrayList<>();
    for (String requested : context.getOperation().getCacheNames()) {
      String name = requested;
      if (DEPLOYMENT_CACHE.equals(requested)
          && context.getTarget() instanceof DeploymentResourceLoader<?>) {
        Object[] arguments = context.getArgs();
        if (arguments.length != 2 || !(arguments[1] instanceof ResourceReader<?> reader)) {
          throw new IllegalStateException(
              "Activiti deployment-resource cache requires an explicit typed reader.");
        }
        name = requested + "::reader:" + readerBeanName(reader);
      }
      Cache cache = managers.getObject().getCache(name);
      if (cache == null)
        throw new IllegalStateException("No cache available for the requested operation.");
      resolved.add(cache);
    }
    return resolved;
  }

  /**
   * Uses stable bean identity rather than reader class alone, since one class may have different
   * selectors.
   *
   * @param reader actual reader instance passed by Activiti
   * @return registered bean name, stable across restarts with the same application configuration
   */
  private String readerBeanName(ResourceReader<?> reader) {
    for (String name : beans.getBeanNamesForType(ResourceReader.class, false, false)) {
      if (beans.getBean(name) == reader) return name;
    }
    throw new IllegalStateException(
        "Register the Activiti resource reader as a named bean before caching its typed resources.");
  }
}
