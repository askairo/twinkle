package com.twinkle.common.utils.concurrent;

import com.alibaba.ttl.threadpool.TtlExecutors;
import com.twinkle.common.async.AsyncThreadPoolHolder;
import com.twinkle.common.async.wrapper.AsyncResultWrapper;
import com.twinkle.common.async.wrapper.AsyncTaskWrapper;
import com.twinkle.common.async.wrapper.DelegatingRequestContextExecutorService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;

/**
 * 上下文透传异步执行器。
 *
 * <p>用途：统一承接即时异步执行能力，包括单任务提交、批量任务执行、批量并行聚合；并自动透传
 * SecurityContext、RequestAttributes、TTL 变量。
 *
 * <p>与其他异步工具区别：
 *
 * <p>1) 本类：统一即时异步（单任务 + 批量 + 聚合）并透传上下文。 2) {@link DelayedAsyncExecutor}：用于延迟调度执行。
 */
@Slf4j
public class ContextAwareAsyncExecutor {

  /** 统一包装层：TTL -> Security -> RequestContext */
  private static class ExecutorHolder {
    private static final ExecutorService INSTANCE = createExecutor();

    private static ExecutorService createExecutor() {
      ExecutorService ex = AsyncThreadPoolHolder.getExecutor();
      ex = new DelegatingRequestContextExecutorService(ex);
      ex = new DelegatingSecurityContextExecutorService(ex);
      return TtlExecutors.getTtlExecutorService(ex);
    }
  }

  private ContextAwareAsyncExecutor() {}

  /**
   * 获取统一的上下文透传线程池。
   *
   * <p>该执行器会自动透传 RequestContext、SecurityContext 与 TTL 变量，适合作为
   * CompletableFuture 的自定义 executor。
   *
   * @return 上下文透传执行器
   */
  public static ExecutorService getExecutor() {
    return ExecutorHolder.INSTANCE;
  }

  /**
   * 异步执行任务（不阻塞当前线程）。
   *
   * <p>任务异常会在内部记录日志，不向调用方抛出。
   *
   * @param task 待执行任务
   */
  public static void execute(Runnable task) {
    getExecutor().execute(wrap(task));
  }

  /**
   * 异步执行任务并同步等待结果。
   *
   * <p>该方法会阻塞直到任务完成；执行异常会记录日志并返回 {@code null}。
   *
   * @param task 待执行任务
   * @param <T> 结果类型
   * @return 任务结果；异常时返回 {@code null}
   */
  public static <T> T execute(Callable<T> task) {
    try {
      return CompletableFuture.supplyAsync(
              () -> {
                try {
                  return task.call();
                } catch (Exception e) {
                  throw new CompletionException(e);
                }
              },
              getExecutor())
          .join();
    } catch (Exception e) {
      log.error("异步任务执行异常", e);
      return null;
    }
  }

  /**
   * 并发执行多任务并聚合成功结果。
   *
   * <p>若全部任务失败或结果均为空，则抛出聚合异常。
   *
   * @param tasks 任务列表（每个任务需提供 sourceName）
   * @param <T> 返回元素类型
   * @return 成功且非空结果列表
   */
  public static <T> List<T> execute(List<AsyncTaskWrapper<T>> tasks) {
    List<CompletableFuture<AsyncResultWrapper<T>>> futures =
        tasks.stream()
            .map(
                task ->
                    CompletableFuture.supplyAsync(task.getTask(), getExecutor())
                        .handle(
                            (res, ex) ->
                                ex == null
                                    ? AsyncResultWrapper.<T>success(res, task.getSource())
                                    : AsyncResultWrapper.<T>failure(task.getSource(), ex)))
            .toList();

    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

    List<T> resultList = new ArrayList<>();
    List<String> errorMessages = new ArrayList<>();
    for (CompletableFuture<AsyncResultWrapper<T>> future : futures) {
      AsyncResultWrapper<T> result = future.join();
      if (result.isSuccess() && result.getData() != null) {
        resultList.add(result.getData());
      } else {
        errorMessages.add(
            result.getSource()
                + "："
                + (result.getEx() != null ? result.getEx().getCause().getMessage() : "未知异常"));
      }
    }

    if (resultList.isEmpty() && !errorMessages.isEmpty()) {
      throw new RuntimeException(String.join("；\n  ", errorMessages));
    }
    return resultList;
  }

  /**
   * 批量异步执行任务（不等待完成）。
   *
   * @param tasks 任务列表
   */
  public static void executeAllAsync(List<Runnable> tasks) {
    submitAll(tasks);
  }

  /**
   * 批量异步执行任务并按超时等待完成。
   *
   * <p>超时或异常仅记录 warn 日志，不向调用方抛出异常。
   *
   * @param tasks 任务列表
   * @param timeout 超时时长
   * @param unit 超时单位
   */
  public static void awaitAllWithin(List<Runnable> tasks, long timeout, TimeUnit unit) {
    if (tasks == null || tasks.isEmpty()) {
      return;
    }
    try {
      submitAll(tasks).get(timeout, unit);
    } catch (Exception e) {
      log.warn("批量异步任务超时或异常: {}", e.getMessage());
    }
  }

  /**
   * 提交批量任务并返回聚合 Future。
   *
   * @param tasks 任务列表
   * @return 批量任务聚合 Future
   */
  private static CompletableFuture<Void> submitAll(List<Runnable> tasks) {
    if (tasks == null || tasks.isEmpty()) {
      return CompletableFuture.completedFuture(null);
    }
    CompletableFuture<?>[] futures =
        tasks.stream()
            .map(task -> CompletableFuture.runAsync(wrap(task), getExecutor()))
            .toArray(CompletableFuture[]::new);
    return CompletableFuture.allOf(futures);
  }

  /**
   * 包装任务统一处理异常，避免异常中断线程池工作线程。
   *
   * @param task 原始任务
   * @return 包装后的安全任务
   */
  private static Runnable wrap(Runnable task) {
    return () -> {
      try {
        task.run();
      } catch (Exception e) {
        log.error("异步任务执行失败", e);
      }
    };
  }
}

