package com.twinkle.platform.starter.async;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Provides the shared task and scheduled executors. Pool sizes come from application properties.
 */
@AutoConfiguration
@ConditionalOnProperty(
    prefix = "twinkle.thread-pool",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class TwinkleThreadPoolAutoConfiguration {
  private static final Logger log =
      LoggerFactory.getLogger(TwinkleThreadPoolAutoConfiguration.class);
  private static final int CPU_CORES = Runtime.getRuntime().availableProcessors();

  @Value("${twinkle.thread-pool.core-pool-size:0}")
  private int configuredCorePoolSize;

  @Value("${twinkle.thread-pool.max-pool-size:0}")
  private int configuredMaxPoolSize;

  @Value("${twinkle.thread-pool.queue-capacity:200}")
  private int queueCapacity;

  @Value("${twinkle.thread-pool.keep-alive-seconds:120}")
  private int keepAliveSeconds;

  @Value("${twinkle.thread-pool.scheduled-core-pool-size:0}")
  private int configuredScheduledCorePoolSize;

  /**
   * @return immediate async executor named {@code threadPoolTaskExecutor}
   */
  @Bean(name = "threadPoolTaskExecutor")
  @ConditionalOnMissingBean(name = "threadPoolTaskExecutor")
  public ThreadPoolTaskExecutor threadPoolTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(resolveCorePoolSize());
    executor.setMaxPoolSize(resolveMaxPoolSize());
    executor.setQueueCapacity(queueCapacity);
    executor.setKeepAliveSeconds(keepAliveSeconds);
    executor.setThreadNamePrefix("async-task-pool-");
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
    executor.initialize();
    return executor;
  }

  /**
   * @return delayed executor named {@code scheduledExecutorService}
   */
  @Bean(name = "scheduledExecutorService")
  @ConditionalOnMissingBean(name = "scheduledExecutorService")
  public ScheduledExecutorService scheduledExecutorService() {
    return new ScheduledThreadPoolExecutor(
        resolveScheduledCorePoolSize(),
        new BasicThreadFactory.Builder().namingPattern("schedule-pool-%d").daemon(true).build(),
        new ThreadPoolExecutor.CallerRunsPolicy()) {
      @Override
      protected void afterExecute(Runnable runnable, Throwable error) {
        super.afterExecute(runnable, error);
        logTaskFailure(runnable, error);
      }
    };
  }

  private int resolveCorePoolSize() {
    return configuredCorePoolSize > 0 ? configuredCorePoolSize : CPU_CORES * 2;
  }

  private int resolveMaxPoolSize() {
    return configuredMaxPoolSize > 0 ? configuredMaxPoolSize : resolveCorePoolSize() * 2;
  }

  private int resolveScheduledCorePoolSize() {
    return configuredScheduledCorePoolSize > 0
        ? configuredScheduledCorePoolSize
        : resolveCorePoolSize();
  }

  private static void logTaskFailure(Runnable runnable, Throwable error) {
    Throwable failure = error;
    if (failure == null && runnable instanceof Future<?> future && future.isDone()) {
      try {
        future.get();
      } catch (CancellationException cancelled) {
        failure = cancelled;
      } catch (ExecutionException execution) {
        failure = execution.getCause();
      } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
      }
    }
    if (failure != null) {
      log.error(failure.getMessage(), failure);
    }
  }
}
