package com.twinkle.activiti.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import java.util.List;
import org.activiti.spring.process.model.ProcessExtensionModel;
import org.activiti.spring.resources.DeploymentResourceLoader;
import org.activiti.spring.resources.ResourceReader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.interceptor.CacheOperationInvocationContext;
import org.springframework.cache.interceptor.CacheableOperation;

/**
 * Reproduces same-deployment/different-reader collisions without a database or Spring application.
 */
class ActivitiResourceCacheResolverTest {
  /**
   * Both readers deliberately have the same runtime class: a class-name-only partition is
   * insufficient.
   */
  @Test
  @SuppressWarnings("unchecked")
  void sameDeploymentAndSameReaderClassKeepDifferentTypedResults() throws Exception {
    var factory = new DefaultListableBeanFactory();
    ResourceReader<String> xml = mock(ResourceReader.class);
    ResourceReader<ProcessExtensionModel> extensions = mock(ResourceReader.class);
    assertEquals(xml.getClass(), extensions.getClass());
    factory.registerSingleton("bpmnTextReader", xml);
    factory.registerSingleton("extensionModelReader", extensions);
    var manager = new ConcurrentMapCacheManager();
    var resolver = resolver(manager, factory);
    Cache xmlCache =
        resolver.resolveCaches(invocation("deploymentResourcesById", xml)).iterator().next();
    Cache modelCache =
        resolver.resolveCaches(invocation("deploymentResourcesById", extensions)).iterator().next();
    assertNotEquals(xmlCache.getName(), modelCache.getName());
    xmlCache.put("shared-deployment", List.of("synthetic BPMN text"));
    assertNull(modelCache.get("shared-deployment"));
    var model = new ProcessExtensionModel();
    model.setId("fixture-model");
    modelCache.put("shared-deployment", List.of(model));
    assertInstanceOf(
        ProcessExtensionModel.class,
        ((List<?>) modelCache.get("shared-deployment").get()).getFirst());
    assertEquals(
        "synthetic BPMN text", ((List<?>) xmlCache.get("shared-deployment").get()).getFirst());
  }

  /** Ordinary application cache names are not rewritten by the engine-specific adapter. */
  @Test
  void ordinaryCacheNamesArePreserved() throws Exception {
    var manager = new ConcurrentMapCacheManager();
    var resolver = resolver(manager, new DefaultListableBeanFactory());
    assertEquals(
        "business-fixture",
        resolver
            .resolveCaches(invocation("business-fixture", mock(ResourceReader.class)))
            .iterator()
            .next()
            .getName());
  }

  /**
   * Unknown, unnamed readers must fail explicitly rather than share a potentially incorrect typed
   * value.
   */
  @Test
  void unregisteredReadersFailClosed() throws Exception {
    var resolver = resolver(new ConcurrentMapCacheManager(), new DefaultListableBeanFactory());
    assertThrows(
        IllegalStateException.class,
        () ->
            resolver.resolveCaches(
                invocation("deploymentResourcesById", mock(ResourceReader.class))));
  }

  /**
   * Creates only the cache infrastructure needed for this unit fixture.
   *
   * @param manager fixture manager
   * @param factory fixture named-reader registry
   * @return configured resolver
   */
  @SuppressWarnings("unchecked")
  private ActivitiResourceCacheResolver resolver(
      CacheManager manager, DefaultListableBeanFactory factory) {
    ObjectProvider<CacheManager> provider = mock(ObjectProvider.class);
    when(provider.getObject()).thenReturn(manager);
    return new ActivitiResourceCacheResolver(provider, factory);
  }

  /**
   * Models the actual annotated upstream loader method and its deployment key.
   *
   * @param cacheName operation's declared cache
   * @param reader actual reader argument
   * @return intercepted invocation fixture
   * @throws Exception method metadata lookup failure
   */
  @SuppressWarnings("unchecked")
  private CacheOperationInvocationContext<CacheableOperation> invocation(
      String cacheName, ResourceReader<?> reader) throws Exception {
    var builder = new CacheableOperation.Builder();
    builder.setCacheNames(cacheName);
    builder.setKey("#deploymentId");
    CacheOperationInvocationContext<CacheableOperation> invocation =
        mock(CacheOperationInvocationContext.class);
    Method method =
        DeploymentResourceLoader.class.getMethod(
            "loadResourcesForDeployment", String.class, ResourceReader.class);
    when(invocation.getOperation()).thenReturn(builder.build());
    when(invocation.getTarget()).thenReturn(new DeploymentResourceLoader<>());
    when(invocation.getMethod()).thenReturn(method);
    when(invocation.getArgs()).thenReturn(new Object[] {"shared-deployment", reader});
    return invocation;
  }
}
