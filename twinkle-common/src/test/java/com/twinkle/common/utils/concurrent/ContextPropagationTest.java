package com.twinkle.common.utils.concurrent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.alibaba.ttl.threadpool.TtlExecutors;
import com.twinkle.common.async.wrapper.DelegatingRequestContextExecutorService;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** 验证统一异步包装链的上下文透传与工作线程清理，不启动 Spring。 */
class ContextPropagationTest {
  /** 请求、安全与 TTL 随任务传播，执行完毕不污染复用线程。 */
  @Test
  void propagatesContextWithoutLeakingToReusedWorker() throws Exception {
    ExecutorService raw = Executors.newSingleThreadExecutor();
    TransmittableThreadLocal<String> trace = new TransmittableThreadLocal<>();
    try {
      raw.submit(() -> null).get(5, TimeUnit.SECONDS);
      ExecutorService wrapped =
          TtlExecutors.getTtlExecutorService(
              new DelegatingSecurityContextExecutorService(
                  new DelegatingRequestContextExecutorService(raw)));
      SecurityContextHolder.getContext()
          .setAuthentication(
              new UsernamePasswordAuthenticationToken("twinkle-user", null, List.of()));
      ServletRequestAttributes request = new ServletRequestAttributes(new MockHttpServletRequest());
      RequestContextHolder.setRequestAttributes(request);
      trace.set("twinkle-trace");
      wrapped
          .submit(
              () -> {
                assertEquals(
                    "twinkle-user",
                    SecurityContextHolder.getContext().getAuthentication().getName());
                assertSame(request, RequestContextHolder.getRequestAttributes());
                assertEquals("twinkle-trace", trace.get());
              })
          .get(5, TimeUnit.SECONDS);
      raw.submit(
              () -> {
                assertNull(SecurityContextHolder.getContext().getAuthentication());
                assertNull(RequestContextHolder.getRequestAttributes());
                assertNull(trace.get());
              })
          .get(5, TimeUnit.SECONDS);
    } finally {
      trace.remove();
      RequestContextHolder.resetRequestAttributes();
      SecurityContextHolder.clearContext();
      raw.shutdownNow();
      raw.awaitTermination(5, TimeUnit.SECONDS);
    }
  }
}
