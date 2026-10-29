package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.controller.WorkflowController;
import com.twinkle.common.annotation.RepeatSubmit;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.demo.controller.ApplicationController;
import com.twinkle.framework.interceptor.impl.SameUrlDataInterceptor;
import com.twinkle.memo.controller.MemoController;
import com.twinkle.bizexample.controller.BizExampleController;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Contract: sample write endpoints mount {@link RepeatSubmit}, and SameUrlDataInterceptor keeps
 * short-window same-url/same-body duplicate detection without rebuilding the shell.
 */
class RepeatSubmitMountContractTest {

  /** Sample create/submit/approval write methods must carry the existing annotation. */
  @Test
  void sampleWriteEndpointsMountRepeatSubmit() throws Exception {
    assertAnnotated(ApplicationController.class, "create", com.twinkle.demo.domain.dto.ApplicationDTO.class);
    assertAnnotated(ApplicationController.class, "submit", Long.class);
    assertAnnotated(ApplicationController.class, "update", Long.class, com.twinkle.demo.domain.dto.ApplicationDTO.class);
    assertAnnotated(ApplicationController.class, "delete", Long.class);

    assertAnnotated(MemoController.class, "create", com.twinkle.memo.domain.dto.MemoDTO.class);
    assertAnnotated(MemoController.class, "update", Long.class, com.twinkle.memo.domain.dto.MemoDTO.class);
    assertAnnotated(MemoController.class, "remove", Long.class);

    assertAnnotated(BizExampleController.class, "create", com.twinkle.bizexample.domain.dto.BizExampleDTO.class, boolean.class);
    assertAnnotated(BizExampleController.class, "update", Long.class, com.twinkle.bizexample.domain.dto.BizExampleDTO.class, boolean.class);
    assertAnnotated(BizExampleController.class, "submit", Long.class);
    assertAnnotated(BizExampleController.class, "approve", Long.class, com.twinkle.bizexample.domain.dto.BizExampleApprovalDTO.class);
    assertAnnotated(BizExampleController.class, "delete", Long.class);

    assertAnnotated(WorkflowController.class, "approval", com.twinkle.activiti.domain.dto.ApprovalInfo2DTO.class);
    assertAnnotated(WorkflowController.class, "batchApproval", com.twinkle.activiti.domain.dto.BatchApprovalDTO.class);
    assertAnnotated(WorkflowController.class, "invalid", com.twinkle.activiti.domain.dto.ApprovalInfo2DTO.class);
    assertAnnotated(WorkflowController.class, "supplement", com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO.class);
  }

  /**
   * First identical body is allowed and cached; immediate second identical body is blocked; a later
   * different body is allowed again.
   */
  @Test
  void sameUrlDataInterceptorBlocksImmediateDuplicateAndAllowsChangedBody() throws Exception {
    var redis = mock(RedisCache.class);
    Map<String, Object> store = new LinkedHashMap<>();
    doAnswer(inv -> {
      store.put(inv.getArgument(0), inv.getArgument(1));
      return null;
    }).when(redis).setCacheObject(anyString(), any(), anyInt(), any(TimeUnit.class));
    when(redis.getCacheObject(anyString())).thenAnswer(inv -> store.get(inv.getArgument(0)));

    var interceptor = new SameUrlDataInterceptor();
    ReflectionTestUtils.setField(interceptor, "header", "Authorization");
    ReflectionTestUtils.setField(interceptor, "redisCache", redis);

    var annotation = Fixture.class.getMethod("write").getAnnotation(RepeatSubmit.class);
    var first = requestWithBody("{\"title\":\"memo-a\"}");
    assertFalse(interceptor.isRepeatSubmit(first, annotation));
    assertTrue(store.keySet().stream().anyMatch(k -> k.startsWith(CacheConstants.REPEAT_SUBMIT_KEY)));

    var duplicate = requestWithBody("{\"title\":\"memo-a\"}");
    assertTrue(interceptor.isRepeatSubmit(duplicate, annotation));

    var changed = requestWithBody("{\"title\":\"memo-b\"}");
    assertFalse(interceptor.isRepeatSubmit(changed, annotation));
  }

  /** @param type controller class @param name method name @param parameterTypes method signature */
  private static void assertAnnotated(Class<?> type, String name, Class<?>... parameterTypes) throws Exception {
    Method method = type.getMethod(name, parameterTypes);
    assertNotNull(method.getAnnotation(RepeatSubmit.class),
        () -> type.getSimpleName() + "#" + name + " missing @RepeatSubmit");
  }

  /** @param body JSON body shared by duplicate probes @return mock request with Authorization header */
  private static MockHttpServletRequest requestWithBody(String body) {
    var request = new MockHttpServletRequest("POST", "/biz/memos");
    request.addHeader("Authorization", "fixture-token");
    request.setContentType("application/json");
    // Without RepeatedlyRequestWrapper the interceptor falls back to parameter map.
    request.setParameter("payload", body);
    return request;
  }

  /** Annotation carrier for interval/message defaults. */
  static class Fixture {
    /** Fixture write target. */
    @RepeatSubmit
    public void write() {}
  }
}
