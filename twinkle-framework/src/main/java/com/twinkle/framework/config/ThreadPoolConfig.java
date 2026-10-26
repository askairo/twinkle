package com.twinkle.framework.config;

import com.twinkle.common.utils.Threads;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 线程池基础配置（执行器 Bean 定义层）。
 *
 * <p>职责：
 *
 * <p>1) 定义业务通用异步线程池 {@code threadPoolTaskExecutor}，供工具类/业务并发任务复用； 2) 定义调度线程池
 * {@code scheduledExecutorService}，供延迟/定时类任务使用；
 *
 * <p>边界：
 *
 * <p>本类只负责“线程池实例与参数”的提供，不决定具体业务是否延迟执行。 延迟时长与调度策略由调用方决定（例如
 * {@code DelayedAsyncExecutor} 的固定延迟或直接调用 {@code schedule(delay, unit)}）。
 *
 * @author twinkle
 */
@Configuration
public class ThreadPoolConfig {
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

  /**
   * 常用异步任务线程池。
   *
   * <p>用于承载业务侧“立即异步”任务（execute/submit/CompletableFuture）以及 @Async 默认执行器（由
   * AsyncConfig 进行桥接）。
   */
  @Bean(name = "threadPoolTaskExecutor")
  public ThreadPoolTaskExecutor threadPoolTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

    // 核心线程数（保持常驻）
    executor.setCorePoolSize(resolveCorePoolSize());

    // 最大线程数（队列满时启用）
    executor.setMaxPoolSize(resolveMaxPoolSize());

    // 任务队列容量（阻塞队列）
    executor.setQueueCapacity(queueCapacity);

    // 非核心线程的最大空闲时间（秒）
    executor.setKeepAliveSeconds(keepAliveSeconds);

    // 设置线程名前缀，便于日志与线程 dump 排查
    executor.setThreadNamePrefix("async-task-pool-");

    // 当线程数已满且队列也满时，执行拒绝策略：由调用者线程执行任务
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

    // 提前初始化
    executor.initialize();

    return executor;
  }

  /**
   * 执行延迟/定时任务的调度线程池。
   *
   * <p>该 Bean 提供调度能力（如 {@code schedule} / 周期任务），具体延迟时长由调用方在提交任务时传入，
   * 执行器本身不限定固定延迟值。
   */
  @Bean(name = "scheduledExecutorService")
  protected ScheduledExecutorService scheduledExecutorService() {
    return new ScheduledThreadPoolExecutor(
        resolveScheduledCorePoolSize(),
        new BasicThreadFactory.Builder().namingPattern("schedule-pool-%d").daemon(true).build(),
        new ThreadPoolExecutor.CallerRunsPolicy()) {
      @Override
      protected void afterExecute(Runnable r, Throwable t) {
        super.afterExecute(r, t);
        Threads.printException(r, t);
      }
    };
  }
}

