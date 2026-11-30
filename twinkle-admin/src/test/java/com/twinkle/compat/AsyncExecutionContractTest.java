package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.twinkle.TwinkleApplication;
import com.twinkle.common.async.AsyncThreadPoolHolder;
import com.twinkle.common.async.ShutdownManager;
import com.twinkle.common.async.wrapper.AsyncTaskWrapper;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.constant.Constants;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.common.security.context.PermissionContextHolder;
import com.twinkle.common.utils.ServletUtils;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import com.twinkle.common.utils.concurrent.DelayedAsyncExecutor;
import com.twinkle.common.utils.spring.SpringUtils;
import com.twinkle.framework.config.ApplicationConfig;
import com.twinkle.framework.web.service.TokenService;
import com.twinkle.system.async.AsyncFactory;
import com.twinkle.system.domain.SysLogininfor;
import com.twinkle.system.security.SysLoginService;
import com.twinkle.system.service.ISysConfigService;
import com.twinkle.system.service.ISysLogininforService;
import com.twinkle.system.service.ISysUserService;
import java.util.List;
import java.util.TimerTask;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** In-memory executor fixtures only: no Boot application, database or external service. */
class AsyncExecutionContractTest {
  private static final TransmittableThreadLocal<String> TENANT = new TransmittableThreadLocal<>();
  private static AnnotationConfigApplicationContext context;
  private static ThreadPoolTaskExecutor pool;
  private static ScheduledThreadPoolExecutor scheduled;
  private static RedisCache redis;
  private static ISysConfigService config;
  private static AuthenticationManager auth;
  private static ISysUserService users;
  private static TokenService tokens;
  private static ISysLogininforService audit;

  /** Load both real product pools once because the platform executors retain static references. */
  @BeforeAll
  static void configurePools() {
    context = new AnnotationConfigApplicationContext();
    TestPropertyValues.of(
            "twinkle.thread-pool.core-pool-size=1",
            "twinkle.thread-pool.max-pool-size=2",
            "twinkle.thread-pool.queue-capacity=16",
            "twinkle.thread-pool.keep-alive-seconds=45",
            "twinkle.thread-pool.scheduled-core-pool-size=1")
        .applyTo(context);
    registerLoginFixtures();
    context.register(
        ApplicationConfig.class,
        AsyncFixture.class,
        SpringUtils.class,
        ShutdownManager.class,
        SysLoginService.class);
    context.refresh();
    ContextAwareAsyncExecutor.getExecutor();
    pool = context.getBean("threadPoolTaskExecutor", ThreadPoolTaskExecutor.class);
    pool.getThreadPoolExecutor().prestartAllCoreThreads();
    scheduled = context.getBean("scheduledExecutorService", ScheduledThreadPoolExecutor.class);
    scheduled.prestartAllCoreThreads();
  }

  /** Supplies only the login service's external dependencies. */
  private static void registerLoginFixtures() {
    redis = mock(RedisCache.class);
    config = mock(ISysConfigService.class);
    auth = mock(AuthenticationManager.class);
    users = mock(ISysUserService.class);
    tokens = mock(TokenService.class);
    audit = mock(ISysLogininforService.class);
    var beans = context.getBeanFactory();
    beans.registerSingleton("redisCache", redis);
    beans.registerSingleton("configService", config);
    beans.registerSingleton("authenticationManager", auth);
    beans.registerSingleton("userService", users);
    beans.registerSingleton("tokenService", tokens);
    beans.registerSingleton("loginAudit", audit);
    var messages = new StaticMessageSource();
    messages.setUseCodeAsDefaultMessage(true);
    beans.registerSingleton("messageSource", messages);
  }

  /** Release caller context after each fixture. */
  @AfterEach
  void clearCaller() {
    SecurityContextHolder.clearContext();
    RequestContextHolder.resetRequestAttributes();
    PermissionContextHolder.clearContext();
    TENANT.remove();
  }

  /** Spring closes the immediate pool and drains the delayed pool. */
  @AfterAll
  static void shutdownPools() {
    var drained = new CompletableFuture<Void>();
    try {
      if (scheduled != null) {
        scheduled.schedule(() -> drained.complete(null), 50, TimeUnit.MILLISECONDS);
      }
    } finally {
      context.close();
      var spring = new SpringUtils();
      spring.postProcessBeanFactory(null);
      spring.setApplicationContext(null);
    }
    if (scheduled != null) {
      assertTrue(scheduled.isTerminated());
      assertTrue(drained.isDone());
    }
    if (pool != null) {
      assertTrue(pool.getThreadPoolExecutor().isShutdown());
    }
  }

  /**
   * Unqualified Spring async keeps Boot's default pool while the platform resolves its named pool.
   */
  @Test
  void namedImmediatePoolAndBootDefaultKeepSeparateRoutes() throws Exception {
    assertTrue(TwinkleApplication.class.isAnnotationPresent(EnableAsync.class));
    assertEquals(1, pool.getCorePoolSize());
    assertEquals(2, pool.getMaxPoolSize());
    assertEquals(16, pool.getQueueCapacity());
    assertEquals(45, pool.getKeepAliveSeconds());
    assertInstanceOf(
        ThreadPoolExecutor.CallerRunsPolicy.class,
        pool.getThreadPoolExecutor().getRejectedExecutionHandler());
    String platformWorker =
        ContextAwareAsyncExecutor.getExecutor()
            .submit(() -> Thread.currentThread().getName())
            .get(5, TimeUnit.SECONDS);
    assertTrue(platformWorker.startsWith("async-task-pool-"));
    var bootPool = context.getBean("applicationTaskExecutor", ThreadPoolTaskExecutor.class);
    assertNotSame(bootPool, pool);
    String bootWorker = context.getBean(AsyncFixture.class).workerName().get(5, TimeUnit.SECONDS);
    assertTrue(bootWorker.startsWith(bootPool.getThreadNamePrefix()));
    assertTrue(bootWorker.startsWith("task-"));
    assertNotEquals(platformWorker, bootWorker);
  }

  /** Enables Boot's task selection with only the application executors and a synthetic task. */
  @Configuration(proxyBeanMethods = false)
  @EnableAsync
  @ImportAutoConfiguration(TaskExecutionAutoConfiguration.class)
  static class AsyncFixture {
    /**
     * @return the worker used by Spring's unqualified async dispatch
     */
    @Async
    public CompletableFuture<String> workerName() {
      return CompletableFuture.completedFuture(Thread.currentThread().getName());
    }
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

  /**
   * Caller-runs preserves the live request for subsequent audit even when the inline task fails.
   */
  @Test
  void saturatedImmediatePoolPreservesCallerContextAndAudit() throws Exception {
    var release = new CountDownLatch(1);
    var firstWorker = new CountDownLatch(1);
    var running = new CountDownLatch(pool.getMaxPoolSize());
    var finished = new CountDownLatch(pool.getMaxPoolSize() + pool.getQueueCapacity());
    Runnable blockWorker =
        () -> {
          firstWorker.countDown();
          running.countDown();
          try {
            release.await();
          } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
          } finally {
            finished.countDown();
          }
        };
    var raw = pool.getThreadPoolExecutor();
    var preferred = ContextAwareAsyncExecutor.getExecutor();
    try {
      raw.execute(blockWorker);
      assertTrue(firstWorker.await(5, TimeUnit.SECONDS));
      for (int i = 1; i < pool.getMaxPoolSize() + pool.getQueueCapacity(); i++) {
        raw.execute(blockWorker);
      }
      assertTrue(running.await(5, TimeUnit.SECONDS));
      assertEquals(0, raw.getQueue().remainingCapacity());
      // Keep worker creation separate from the synthetic caller-runs submission.
      seedCaller();
      var attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      var request = (MockHttpServletRequest) attributes.getRequest();
      request.setRequestURI("/fixture/report/export");
      request.setRemoteAddr("127.0.0.1");
      request.addHeader("User-Agent", "Mozilla/5.0");
      var authentication = SecurityContextHolder.getContext().getAuthentication();
      var caller = Thread.currentThread();
      ContextAwareAsyncExecutor.execute(
          (Runnable)
              () -> {
                assertSame(caller, Thread.currentThread());
                assertContext();
              });
      assertSame(authentication, SecurityContextHolder.getContext().getAuthentication());
      assertSame(attributes, RequestContextHolder.getRequestAttributes());
      assertEquals("fixture:read", PermissionContextHolder.getContext());
      assertEquals("fixture-tenant", TENANT.get());
      assertThreadPermission("fixture:read");

      RequestContextHolder.resetRequestAttributes();
      PermissionContextHolder.setContext("fixture:thread-only");
      RequestContextHolder.setRequestAttributes(attributes);
      var expected = new IllegalStateException("synthetic inline failure");
      assertSame(
          expected,
          assertThrows(
              IllegalStateException.class,
              () ->
                  preferred.execute(
                      () -> {
                        assertSame(caller, Thread.currentThread());
                        assertContext();
                        PermissionContextHolder.setContext("fixture:changed");
                        throw expected;
                      })));
      assertSame(authentication, SecurityContextHolder.getContext().getAuthentication());
      assertSame(attributes, RequestContextHolder.getRequestAttributes());
      assertEquals("fixture:read", PermissionContextHolder.getContext());
      assertEquals("fixture-tenant", TENANT.get());
      assertThreadPermission("fixture:thread-only");

      PermissionContextHolder.clearContext();
      preferred.execute(
          () -> {
            assertSame(caller, Thread.currentThread());
            assertContext();
            PermissionContextHolder.setContext("fixture:changed");
          });
      assertSame(attributes, RequestContextHolder.getRequestAttributes());
      assertEquals("fixture:read", PermissionContextHolder.getContext());
      assertThreadPermission(null);

      var requestWithoutPermission = new ServletRequestAttributes(new MockHttpServletRequest());
      RequestContextHolder.resetRequestAttributes();
      PermissionContextHolder.setContext("fixture:thread-only");
      RequestContextHolder.setRequestAttributes(requestWithoutPermission);
      preferred.execute(() -> PermissionContextHolder.setContext("fixture:changed"));
      assertSame(requestWithoutPermission, RequestContextHolder.getRequestAttributes());
      assertThreadPermission("fixture:thread-only");
      PermissionContextHolder.clearContext();
      assertNull(PermissionContextHolder.getContext());
      RequestContextHolder.setRequestAttributes(attributes);

      String uri = ServletUtils.getRequest().getRequestURI();
      assertEquals("/fixture/report/export", uri);
      DelayedAsyncExecutor.me()
          .execute(AsyncFactory.recordLogininfor("fixture-export", Constants.LOGIN_SUCCESS, uri));
      verify(audit, timeout(5000))
          .insertLogininfor(
              argThat(
                  record ->
                      "fixture-export".equals(record.getUserName())
                          && uri.equals(record.getMsg())));
    } finally {
      release.countDown();
    }
    assertTrue(finished.await(5, TimeUnit.SECONDS));
    assertWorkerClean();
  }

  /**
   * Reads only the thread's permission fallback by temporarily unbinding the request.
   *
   * @param expected the original thread permission, including null when absent
   */
  private void assertThreadPermission(String expected) {
    var request = RequestContextHolder.getRequestAttributes();
    try {
      RequestContextHolder.resetRequestAttributes();
      assertEquals(expected, PermissionContextHolder.getContext());
    } finally {
      RequestContextHolder.setRequestAttributes(request);
    }
  }

  /** Caller-runs still discards a rejected task when the executor is shut down. */
  @Test
  void callerRunsStillDiscardsOnShutdown() {
    seedCaller();
    var attributes = RequestContextHolder.getRequestAttributes();
    var stopped = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new SynchronousQueue<>());
    stopped.shutdown();
    pool.getThreadPoolExecutor()
        .getRejectedExecutionHandler()
        .rejectedExecution(() -> fail("shutdown must discard this task"), stopped);
    assertSame(attributes, RequestContextHolder.getRequestAttributes());
    assertContext();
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
    var executedAt = new CompletableFuture<Long>();
    long submittedAt = System.nanoTime();
    DelayedAsyncExecutor.me()
        .execute(
            new TimerTask() {
              /**
               * Record only the synthetic actor so failures cannot hide inside a scheduled task.
               */
              @Override
              public void run() {
                executedAt.complete(System.nanoTime());
                completed.complete(
                    SecurityContextHolder.getContext().getAuthentication().getName());
              }
            });
    assertEquals("fixture-actor", completed.get(5, TimeUnit.SECONDS));
    assertTrue(
        executedAt.get(5, TimeUnit.SECONDS) - submittedAt >= TimeUnit.MILLISECONDS.toNanos(10));
    assertNull(
        scheduled
            .submit(() -> SecurityContextHolder.getContext().getAuthentication())
            .get(5, TimeUnit.SECONDS));
  }

  /** Accepted login uses the actual production scheduler to emit a successful audit. */
  @Test
  void successfulLoginAuditsOnTheApplicationScheduler() throws Exception {
    var loginUser = new LoginUser();
    loginUser.setUserId(42L);
    when(config.selectCaptchaEnabled()).thenReturn(true);
    var captchaKey = CacheConstants.CAPTCHA_CODE_KEY + "fixture-id";
    when(redis.getCacheObject(captchaKey)).thenReturn("code");
    when(auth.authenticate(any(UsernamePasswordAuthenticationToken.class)))
        .thenReturn(UsernamePasswordAuthenticationToken.authenticated(loginUser, null, List.of()));
    when(tokens.createToken(loginUser)).thenReturn("fixture-token");
    var logged = new CompletableFuture<SysLogininfor>();
    var auditThread = new CompletableFuture<Thread>();
    doAnswer(
            call -> {
              auditThread.complete(Thread.currentThread());
              logged.complete(call.getArgument(0));
              return null;
            })
        .when(audit)
        .insertLogininfor(any(SysLogininfor.class));
    var request = new MockHttpServletRequest();
    request.setRemoteAddr("127.0.0.1");
    request.addHeader("User-Agent", "Mozilla/5.0");
    RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

    assertEquals(
        "fixture-token",
        context
            .getBean(SysLoginService.class)
            .login("fixture-user", "fixture-input", "code", "fixture-id"));
    verify(redis).deleteObject(captchaKey);
    verify(users).updateUserProfile(any());
    var loginAudit = logged.get(5, TimeUnit.SECONDS);
    assertEquals("fixture-user", loginAudit.getUserName());
    assertEquals(Constants.SUCCESS, loginAudit.getStatus());
    var worker = auditThread.get(5, TimeUnit.SECONDS);
    assertTrue(worker.getName().startsWith("schedule-pool-"));
    assertTrue(worker.isDaemon());
    assertEquals(1, scheduled.getCorePoolSize());
    assertInstanceOf(
        ThreadPoolExecutor.CallerRunsPolicy.class, scheduled.getRejectedExecutionHandler());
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
