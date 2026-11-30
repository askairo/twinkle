package com.twinkle.framework.config;

import com.alibaba.ttl.TransmittableThreadLocal.Transmitter;
import com.twinkle.common.config.AliDingTalkConfig;
import com.twinkle.common.config.AliOSSConfig;
import com.twinkle.common.config.TwinkleConfig;
import com.twinkle.common.security.context.PermissionContextHolder;
import com.twinkle.common.utils.Threads;
import java.util.Objects;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * 主站配置及平台 common 属性绑定。Jackson 时区与 Mapper 扫描已分别交给 starter 和应用入口。
 *
 * @author twinkle
 */
@Configuration
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableConfigurationProperties({TwinkleConfig.class, AliOSSConfig.class, AliDingTalkConfig.class})
public class ApplicationConfig {

  /**
   * Provides the named pool used by the platform's immediate executor. Boot keeps its default
   * executor for unqualified Spring async methods.
   *
   * @param corePoolSize configured core size, if positive
   * @param maxPoolSize configured maximum size, if positive
   * @param queueCapacity number of tasks allowed to wait for a worker
   * @param keepAliveSeconds idle lifetime for workers above the core size
   * @return immediate pool initialized and shut down by Spring
   */
  @Bean(defaultCandidate = false)
  @ConditionalOnMissingBean(name = "threadPoolTaskExecutor")
  @ConditionalOnProperty(
      prefix = "twinkle.thread-pool",
      name = "enabled",
      havingValue = "true",
      matchIfMissing = true)
  public ThreadPoolTaskExecutor threadPoolTaskExecutor(
      @Value("${twinkle.thread-pool.core-pool-size:0}") int corePoolSize,
      @Value("${twinkle.thread-pool.max-pool-size:0}") int maxPoolSize,
      @Value("${twinkle.thread-pool.queue-capacity:200}") int queueCapacity,
      @Value("${twinkle.thread-pool.keep-alive-seconds:120}") int keepAliveSeconds) {
    int resolvedCorePoolSize = resolveCorePoolSize(corePoolSize);
    var executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(resolvedCorePoolSize);
    executor.setMaxPoolSize(maxPoolSize > 0 ? maxPoolSize : resolvedCorePoolSize * 2);
    executor.setQueueCapacity(queueCapacity);
    executor.setKeepAliveSeconds(keepAliveSeconds);
    executor.setThreadNamePrefix("async-task-pool-");
    executor.setRejectedExecutionHandler(
        new ThreadPoolExecutor.CallerRunsPolicy() {
          /**
           * Restores the live caller's context after a platform-wrapped task runs inline.
           *
           * @param task rejected task, possibly wrapped by the platform
           * @param pool executor that rejected the task
           */
          @Override
          public void rejectedExecution(Runnable task, ThreadPoolExecutor pool) {
            var request = RequestContextHolder.getRequestAttributes();
            // Read the request's own value without confusing it with the thread fallback.
            var callerTtl = Transmitter.capture();
            var backup = Transmitter.clear();
            try {
              String requestPermission = PermissionContextHolder.getContext();
              Transmitter.replay(callerTtl);
              try {
                super.rejectedExecution(task, pool);
              } finally {
                if (RequestContextHolder.getRequestAttributes() != request) {
                  RequestContextHolder.setRequestAttributes(request);
                }
                if (request != null) {
                  PermissionContextHolder.clearContext();
                  if (!Objects.equals(requestPermission, PermissionContextHolder.getContext())) {
                    PermissionContextHolder.setContext(requestPermission);
                  }
                }
              }
            } finally {
              // The inner platform wrapper clears the permission TTL after its own restore.
              // Restore last, after setContext has finished updating the request attribute.
              Transmitter.restore(backup);
            }
          }
        });
    return executor;
  }

  /**
   * Provides the named scheduler used by delayed login and operation audit tasks.
   *
   * @param scheduledCorePoolSize configured scheduler size, if positive
   * @param corePoolSize configured fallback size, if positive
   * @return scheduler with the existing worker and graceful shutdown policies
   */
  @Bean(defaultCandidate = false, destroyMethod = "close")
  @ConditionalOnMissingBean(name = "scheduledExecutorService")
  @ConditionalOnProperty(
      prefix = "twinkle.thread-pool",
      name = "enabled",
      havingValue = "true",
      matchIfMissing = true)
  public ScheduledExecutorService scheduledExecutorService(
      @Value("${twinkle.thread-pool.scheduled-core-pool-size:0}") int scheduledCorePoolSize,
      @Value("${twinkle.thread-pool.core-pool-size:0}") int corePoolSize) {
    return new ScheduledThreadPoolExecutor(
        scheduledCorePoolSize > 0 ? scheduledCorePoolSize : resolveCorePoolSize(corePoolSize),
        new BasicThreadFactory.Builder().namingPattern("schedule-pool-%d").daemon(true).build(),
        new ThreadPoolExecutor.CallerRunsPolicy()) {
      /**
       * Reports failures captured by the scheduler's futures.
       *
       * @param task completed scheduled task
       * @param failure failure reported directly by the executor, if any
       */
      @Override
      protected void afterExecute(Runnable task, Throwable failure) {
        super.afterExecute(task, failure);
        Threads.printException(task, failure);
      }

      /** Drains pending audit tasks with the same bounded shutdown as the platform consumer. */
      @Override
      public void close() {
        Threads.shutdownAndAwaitTermination(this);
      }
    };
  }

  /**
   * @param configuredSize application core size, if positive
   * @return configured size or the existing CPU-based default
   */
  private static int resolveCorePoolSize(int configuredSize) {
    return configuredSize > 0 ? configuredSize : Runtime.getRuntime().availableProcessors() * 2;
  }
}
