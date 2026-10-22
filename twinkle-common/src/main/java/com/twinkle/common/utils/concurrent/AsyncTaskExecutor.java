package com.twinkle.common.utils.concurrent;

import com.twinkle.common.async.wrapper.AsyncTaskWrapper;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * 兼容类：请优先使用 {@link ContextAwareAsyncExecutor}。
 *
 * <p>历史命名与 Spring 的 {@code AsyncTaskExecutor} 接口同名，语义不够明确，后续建议逐步迁移。
 */
@Deprecated
public class AsyncTaskExecutor {

  /**
   * 并发执行多任务，返回所有成功结果，如果所有任务失败或结果都为空，则抛出异常
   *
   * @param tasks 任务列表，每个任务需提供 sourceName 标识其来源
   * @param <T> 返回元素类型
   * @return 成功的非空结果聚合
   */
  public static <T> List<T> execute(List<AsyncTaskWrapper<T>> tasks) {
    return ContextAwareAsyncExecutor.execute(tasks);
  }

  /**
   * 异步执行任务，无返回值
   *
   * @param task 任务
   */
  public static void execute(Runnable task) {
    ContextAwareAsyncExecutor.execute(task);
  }
}

