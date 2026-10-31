package com.twinkle.common.async.wrapper;

import com.twinkle.common.security.context.PermissionContextHolder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.AllArgsConstructor;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * 带有 RequestContext 的 ExecutorService 包装器
 *
 * @author twinkle
 */
@AllArgsConstructor
public class DelegatingRequestContextExecutorService implements ExecutorService {

  private final ExecutorService delegate;

  @Override
  public void execute(Runnable command) {
    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
    delegate.execute(
        () -> {
          try {
            if (attributes != null) {
              RequestContextHolder.setRequestAttributes(attributes);
            }
            command.run();
          } finally {
            RequestContextHolder.resetRequestAttributes();
            PermissionContextHolder.clearContext();
          }
        });
  }

  @Override
  public <T> Future<T> submit(Callable<T> task) {
    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
    return delegate.submit(
        () -> {
          try {
            if (attributes != null) {
              RequestContextHolder.setRequestAttributes(attributes);
            }
            return task.call();
          } finally {
            RequestContextHolder.resetRequestAttributes();
            PermissionContextHolder.clearContext();
          }
        });
  }

  @Override
  public <T> Future<T> submit(Runnable task, T result) {
    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
    return delegate.submit(
        (Runnable)
            () -> {
              try {
                if (attributes != null) {
                  RequestContextHolder.setRequestAttributes(attributes);
                }
                task.run();
              } finally {
                RequestContextHolder.resetRequestAttributes();
                PermissionContextHolder.clearContext();
              }
            },
        result);
  }

  @Override
  public Future<?> submit(Runnable task) {
    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
    return delegate.submit(
        () -> {
          try {
            if (attributes != null) {
              RequestContextHolder.setRequestAttributes(attributes);
            }
            task.run();
          } finally {
            RequestContextHolder.resetRequestAttributes();
            PermissionContextHolder.clearContext();
          }
        });
  }

  @Override
  public void shutdown() {
    delegate.shutdown();
  }

  @Override
  public List<Runnable> shutdownNow() {
    return delegate.shutdownNow();
  }

  @Override
  public boolean isShutdown() {
    return delegate.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return delegate.isTerminated();
  }

  @Override
  public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
    return delegate.awaitTermination(timeout, unit);
  }

  @Override
  public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks)
      throws InterruptedException {
    return delegate.invokeAll(tasks);
  }

  @Override
  public <T> List<Future<T>> invokeAll(
      Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit)
      throws InterruptedException {
    return delegate.invokeAll(tasks, timeout, unit);
  }

  @Override
  public <T> T invokeAny(Collection<? extends Callable<T>> tasks)
      throws InterruptedException, ExecutionException {
    return delegate.invokeAny(tasks);
  }

  @Override
  public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit)
      throws InterruptedException, ExecutionException, TimeoutException {
    return delegate.invokeAny(tasks, timeout, unit);
  }
}
