package com.twinkle.common.utils.concurrent;

import com.twinkle.common.utils.Threads;
import com.twinkle.common.utils.spring.SpringUtils;
import java.util.TimerTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 延迟异步执行器。
 *
 * <p>用途：用于“延迟几毫秒后再执行”的轻量任务（如操作日志、登录日志）。基于 {@code scheduledExecutorService} 调度，延迟语义来自 {@code
 * schedule(delay, unit)} 参数。
 *
 * <p>与其他异步工具区别：
 *
 * <p>1) 本类：强调“延迟调度”。 2) {@link ContextAwareAsyncExecutor}：统一即时异步（单任务 + 批量 +
 * 聚合）并透传上下文（Security/Request/TTL）。
 */
public class DelayedAsyncExecutor {
  /** 默认操作延迟（毫秒） */
  private static final int OPERATE_DELAY_TIME = 10;

  /** 异步任务调度线程池 */
  private final ScheduledExecutorService executor = SpringUtils.getBean("scheduledExecutorService");

  private DelayedAsyncExecutor() {}

  private static final DelayedAsyncExecutor ME = new DelayedAsyncExecutor();

  public static DelayedAsyncExecutor me() {
    return ME;
  }

  /**
   * 固定延迟后执行任务。
   *
   * @param task 延迟执行任务
   */
  public void execute(TimerTask task) {
    SecurityContext currentContext = SecurityContextHolder.getContext();
    executor.schedule(
        () -> {
          try {
            SecurityContextHolder.setContext(currentContext);
            task.run();
          } finally {
            SecurityContextHolder.clearContext();
          }
        },
        OPERATE_DELAY_TIME,
        TimeUnit.MILLISECONDS);
  }

  /** 关闭调度线程池。 */
  public void shutdown() {
    Threads.shutdownAndAwaitTermination(executor);
  }
}
