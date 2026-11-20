package com.twinkle.common.core.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.twinkle.common.exception.ServiceException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/** Ordinary-jar ApiResult builders keep established codes without Spring MVC. */
class ExceptionApiResultsTest {
  private final JsonMapper json = JsonMapper.builder().build();

  @Test
  void accessDeniedKeepsForbiddenCode() {
    ApiResult<Void> result = ExceptionApiResults.accessDenied();
    assertEquals(403, result.getCode());
    assertFalse(json.valueToTree(result).has("data"));
  }

  @Test
  void serviceExceptionPreservesBusinessCode() {
    ApiResult<Void> withCode =
        ExceptionApiResults.serviceException(new ServiceException("fixture-conflict", 409));
    assertEquals(409, withCode.getCode());
    assertEquals("fixture-conflict", withCode.getMsg());
    ApiResult<Void> withoutCode =
        ExceptionApiResults.serviceException(new ServiceException("fixture-failed"));
    assertEquals(500, withoutCode.getCode());
  }

  @Test
  void unauthorizedUsesBusiness401Envelope() {
    ApiResult<Void> result = ExceptionApiResults.unauthorized("/fixture-private");
    assertEquals(401, result.getCode());
    assertEquals("请求访问：/fixture-private，认证失败，无法访问系统资源", result.getMsg());
    assertNull(result.getData());
  }
}
