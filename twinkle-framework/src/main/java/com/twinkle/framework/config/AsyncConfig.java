package com.twinkle.framework.config;

import java.util.concurrent.Executor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Spring @Async 适配配置（执行器绑定层）。
 *
 * <p>职责：
 *
 * <p>1) 为 {@code @Async} 指定默认执行器； 2) 提供 @Async 的未捕获异常处理器。
 *
 * <p>与 ThreadPoolConfig 的区别：
 *
 * <p>- ThreadPoolConfig 负责“定义线程池 Bean”； - 本类负责“把 @Async 路由到哪个线程池”。
 *
 * <p>当前策略：复用 {@code threadPoolTaskExecutor}，避免 @Async 与业务并发工具类使用不同线程池。
 */
@Slf4j
@EnableAsync
@Configuration
public class AsyncConfig implements AsyncConfigurer {
  @Autowired
  @Qualifier("threadPoolTaskExecutor")
  private ThreadPoolTaskExecutor threadPoolTaskExecutor;

  /**
   * Spring @Async 默认执行器。
   *
   * <p>统一使用 framework 中的 {@code threadPoolTaskExecutor}，避免 @Async 与业务异步工具类（如
   * AsyncTaskExecutor/AsyncSecurityExecutor）线程池分裂。
   *
   * @return 统一线程池
   */
  @Override
  public Executor getAsyncExecutor() {
    log.info(
        "@Async 使用统一线程池: corePoolSize={}, maxPoolSize={}, queueCapacity={}",
        threadPoolTaskExecutor.getCorePoolSize(),
        threadPoolTaskExecutor.getMaxPoolSize(),
        threadPoolTaskExecutor.getThreadPoolExecutor().getQueue().remainingCapacity());
    return threadPoolTaskExecutor;
  }

  /**
   * Spring @Async 未捕获异常处理器。
   *
   * <p>用于处理返回值为 {@code void} 的 @Async 方法异常记录，便于排障。
   */
  @Override
  public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
    return (ex, method, params) -> {
      log.error("异步任务执行异常：");
      log.error("方法：{}", method.getName());
      log.error("参数：{}", params);
      log.error("异常信息：{}", ex.getMessage());
      log.error("", ex);
    };
  }
}

