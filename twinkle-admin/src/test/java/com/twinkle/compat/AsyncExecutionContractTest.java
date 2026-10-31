package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.twinkle.common.async.AsyncThreadPoolHolder;
import com.twinkle.common.async.ShutdownManager;
import com.twinkle.common.async.wrapper.AsyncTaskWrapper;
import com.twinkle.common.security.context.PermissionContextHolder;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import com.twinkle.common.utils.concurrent.DelayedAsyncExecutor;
import com.twinkle.common.utils.spring.SpringUtils;
import java.util.List;
import java.util.TimerTask;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** In-memory executor fixtures only: no Boot application, database or external service. */
class AsyncExecutionContractTest {
  private static final TransmittableThreadLocal<String> TENANT = new TransmittableThreadLocal<>();
  private static ThreadPoolTaskExecutor pool;
  private static ScheduledThreadPoolExecutor scheduled;

  /** Bind the real preferred executors to two fixture-only single-worker pools. */
  @BeforeAll
  static void configurePools() {
    pool = new ThreadPoolTaskExecutor();
    pool.setCorePoolSize(1);
    pool.setMaxPoolSize(1);
    pool.setThreadNamePrefix("contract-immediate-");
    pool.initialize();
    pool.getThreadPoolExecutor().prestartAllCoreThreads();
    scheduled = spy(new ScheduledThreadPoolExecutor(1));
    scheduled.prestartAllCoreThreads();
    var factory = new DefaultListableBeanFactory();
    factory.registerSingleton("threadPoolTaskExecutor", pool);
    factory.registerSingleton("scheduledExecutorService", scheduled);
    new SpringUtils().postProcessBeanFactory(factory);
  }

  /** Release caller context after each fixture. */
  @AfterEach
  void clearCaller() {
    SecurityContextHolder.clearContext();
    RequestContextHolder.resetRequestAttributes();
    PermissionContextHolder.clearContext();
    TENANT.remove();
  }

  /** The migrated lifecycle manager must close the same delayed pool. */
  @AfterAll
  static void shutdownPools() {
    new ShutdownManager().destroy();
    assertTrue(scheduled.isShutdown());
    pool.shutdown();
  }

  /** Seed independent security, request and TTL values for one submitting caller. */
  private void seedCaller() {
    SecurityContextHolder.getContext()
        .setAuthentication(
            new UsernamePasswordAuthenticationToken("fixture-actor", "unused", List.of()));
    RequestContextHolder.setRequestAttributes(
        new ServletRequestAttributes(new MockHttpServletRequest()));
    PermissionContextHolder.setContext("fixture:read");
    TENANT.set("fixture-tenant");
  }

  /** Verify all advertised immediate contexts inside a worker. */
  private void assertContext() {
    assertEquals("fixture-actor", SecurityContextHolder.getContext().getAuthentication().getName());
    assertNotNull(RequestContextHolder.getRequestAttributes());
    assertEquals("fixture:read", PermissionContextHolder.getContext());
    assertEquals("fixture-tenant", TENANT.get());
  }

  /** A raw follow-up on the same worker must not see the previous request's state. */
  private void assertWorkerClean() throws Exception {
    pool.getThreadPoolExecutor()
        .submit(
            () -> {
              assertNull(SecurityContextHolder.getContext().getAuthentication());
              assertNull(RequestContextHolder.getRequestAttributes());
              assertNull(PermissionContextHolder.getContext());
              assertNull(TENANT.get());
            })
        .get(5, TimeUnit.SECONDS);
  }

  /** Direct CompletableFuture/submit consumers retain contexts without the removed alias. */
  @Test
  void executorSubmitPropagatesAndCleansContexts() throws Exception {
    seedCaller();
    ContextAwareAsyncExecutor.getExecutor().submit(this::assertContext).get(5, TimeUnit.SECONDS);
    assertWorkerClean();
    assertEquals("fixture-actor", SecurityContextHolder.getContext().getAuthentication().getName());
  }

  /** Both public immediate task shapes use the same context-aware pool. */
  @Test
  void callableAndRunnableUsePreferredExecutor() throws Exception {
    seedCaller();
    assertEquals(
        "result",
        ContextAwareAsyncExecutor.execute(
            (Callable<String>)
                () -> {
                  assertContext();
                  return "result";
                }));
    var result = new CompletableFuture<Void>();
    ContextAwareAsyncExecutor.execute(
        () -> {
          try {
            assertContext();
            result.complete(null);
          } catch (Throwable error) {
            result.completeExceptionally(error);
          }
        });
    result.get(5, TimeUnit.SECONDS);
    assertWorkerClean();
  }

  /** Partial aggregation retains successful source order and does not leak caller context. */
  @Test
  void aggregatePreservesSuccessOrder() throws Exception {
    seedCaller();
    var values =
        ContextAwareAsyncExecutor.execute(
            List.of(
                AsyncTaskWrapper.of(
                    () -> {
                      assertContext();
                      return "first";
                    },
                    "first"),
                AsyncTaskWrapper.<String>of(
                    () -> {
                      throw new IllegalStateException("synthetic failure");
                    },
                    "failed"),
                AsyncTaskWrapper.of(() -> "last", "last")));
    assertEquals(List.of("first", "last"), values);
    assertWorkerClean();
  }

  /** Entirely failed or null aggregate results must still reject rather than report success. */
  @Test
  void aggregateRejectsAllFailedOrNullResults() {
    var failure =
        assertThrows(
            RuntimeException.class,
            () ->
                ContextAwareAsyncExecutor.execute(
                    List.of(
                        AsyncTaskWrapper.<String>of(
                            () -> {
                              throw new IllegalStateException("synthetic failure");
                            },
                            "failed"))));
    assertTrue(failure.getMessage().contains("failed"));
    assertThrows(
        RuntimeException.class,
        () ->
            ContextAwareAsyncExecutor.execute(
                List.of(AsyncTaskWrapper.<String>of(() -> null, "empty"))));
  }

  /** A fire-and-forget exception is contained and leaves the worker reusable. */
  @Test
  void runnableFailureDoesNotKillOrContaminateWorker() throws Exception {
    seedCaller();
    ContextAwareAsyncExecutor.execute(
        (Runnable)
            () -> {
              throw new IllegalStateException("synthetic asynchronous failure");
            });
    assertWorkerClean();
    assertEquals(
        "next",
        ContextAwareAsyncExecutor.getExecutor().submit(() -> "next").get(5, TimeUnit.SECONDS));
  }

  /** A timeout is bounded waiting, not a claim that already submitted work was cancelled. */
  @Test
  void timeoutDoesNotPretendSubmittedWorkWasCancelled() throws Exception {
    var release = new CountDownLatch(1);
    var finished = new CountDownLatch(1);
    try {
      ContextAwareAsyncExecutor.awaitAllWithin(
          List.of(
              () -> {
                try {
                  release.await();
                  finished.countDown();
                } catch (InterruptedException error) {
                  Thread.currentThread().interrupt();
                }
              }),
          5,
          TimeUnit.MILLISECONDS);
      assertEquals(1L, finished.getCount());
    } finally {
      release.countDown();
    }
    assertTrue(finished.await(5, TimeUnit.SECONDS));
    assertWorkerClean();
  }

  /** Delayed login/log tasks keep their fixed delay and clear security on the reused worker. */
  @Test
  void delayedExecutorPreservesSecurityDelayAndCleanup() throws Exception {
    seedCaller();
    var completed = new CompletableFuture<String>();
    DelayedAsyncExecutor.me()
        .execute(
            new TimerTask() {
              /**
               * Record only the synthetic actor so failures cannot hide inside a scheduled task.
               */
              @Override
              public void run() {
                completed.complete(
                    SecurityContextHolder.getContext().getAuthentication().getName());
              }
            });
    assertEquals("fixture-actor", completed.get(5, TimeUnit.SECONDS));
    verify(scheduled).schedule(any(Runnable.class), eq(10L), eq(TimeUnit.MILLISECONDS));
    assertNull(
        scheduled
            .submit(() -> SecurityContextHolder.getContext().getAuthentication())
            .get(5, TimeUnit.SECONDS));
  }

  /**
   * Preferred immediate access reuses the application pool rather than creating an alias-owned
   * pool.
   */
  @Test
  void preferredExecutorIsStableAndSharesApplicationPool() {
    assertSame(ContextAwareAsyncExecutor.getExecutor(), ContextAwareAsyncExecutor.getExecutor());
    assertSame(pool.getThreadPoolExecutor(), AsyncThreadPoolHolder.getExecutor());
    assertNotSame(AsyncThreadPoolHolder.getExecutor(), ContextAwareAsyncExecutor.getExecutor());
  }
}
