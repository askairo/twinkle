package com.twinkle.common.utils.concurrent;

import java.util.concurrent.ExecutorService;

/**
 * 兼容类：请优先使用 {@link ContextAwareAsyncExecutor}。
 *
 * <p>历史命名容易与“安全专用线程池”混淆，实际职责是“上下文透传执行器”。
 */
@Deprecated
public class AsyncSecurityExecutor {

  public static ExecutorService getExecutor() {
    return ContextAwareAsyncExecutor.getExecutor();
  }

  public static void execute(Runnable task) {
    ContextAwareAsyncExecutor.execute(task);
  }
}

