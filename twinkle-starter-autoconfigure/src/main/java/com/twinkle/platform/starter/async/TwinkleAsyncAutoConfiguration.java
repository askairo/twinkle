package com.twinkle.platform.starter.async;

import java.util.concurrent.Executor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/** Routes {@code @Async} to the shared task executor. */
@AutoConfiguration(after = TwinkleThreadPoolAutoConfiguration.class)
@EnableAsync
@ConditionalOnProperty(
    prefix = "twinkle.async",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class TwinkleAsyncAutoConfiguration implements AsyncConfigurer {
  private static final Logger log = LoggerFactory.getLogger(TwinkleAsyncAutoConfiguration.class);

  @Autowired
  @Qualifier("threadPoolTaskExecutor")
  private ThreadPoolTaskExecutor threadPoolTaskExecutor;

  /**
   * @return the shared task executor
   */
  @Override
  public Executor getAsyncExecutor() {
    log.info(
        "@Async uses the shared pool, corePoolSize={}, maxPoolSize={}",
        threadPoolTaskExecutor.getCorePoolSize(),
        threadPoolTaskExecutor.getMaxPoolSize());
    return threadPoolTaskExecutor;
  }

  /**
   * @return handler that logs void {@code @Async} failures
   */
  @Override
  public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
    return (exception, method, params) ->
        log.error("Async method {} failed", method.getName(), exception);
  }
}
