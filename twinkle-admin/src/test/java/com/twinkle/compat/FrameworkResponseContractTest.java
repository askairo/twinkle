package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.annotation.RepeatSubmit;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.MessageUtils;
import com.twinkle.config.McpAsyncDisconnectHandler;
import com.twinkle.framework.interceptor.RepeatSubmitInterceptor;
import com.twinkle.framework.security.handle.AuthenticationEntryPointImpl;
import com.twinkle.framework.web.exception.GlobalExceptionHandler;
import com.twinkle.framework.web.service.TokenService;
import com.twinkle.system.security.LogoutSuccessHandlerImpl;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.HandlerMethod;
import tools.jackson.databind.json.JsonMapper;

/**
 * Exercise concrete serialization/error seams without starting Spring or touching credential
 * stores.
 */
class FrameworkResponseContractTest {
  private final JsonMapper json = JsonMapper.builder().build();

  /** Anonymous responses preserve the existing HTTP status and business401 distinction. */
  @Test
  void authenticationEntryPreservesStatusAndCodeWithoutExceptionDetails() throws Exception {
    var request = new MockHttpServletRequest("GET", "/fixture-private");
    var response = new MockHttpServletResponse();
    new AuthenticationEntryPointImpl()
        .commence(request, response, new BadCredentialsException("synthetic-auth-secret"));
    var tree = json.readTree(response.getContentAsString());
    assertEquals(200, response.getStatus());
    assertEquals(401, tree.get("code").asInt());
    assertEquals(2, tree.size());
    assertTrue(tree.get("msg").asString().contains("/fixture-private"));
    assertFalse(response.getContentAsString().contains("synthetic-auth-secret"));
  }

  /**
   * Anonymous logout keeps its success message and does not schedule logs or remove any sessions.
   */
  @Test
  void logoutStillReturnsMessageOnlyForAnAbsentSession() throws Exception {
    var request = new MockHttpServletRequest();
    var response = new MockHttpServletResponse();
    var tokens = mock(TokenService.class);
    var handler = new LogoutSuccessHandlerImpl();
    ReflectionTestUtils.setField(handler, "tokenService", tokens);
    try (var messages = mockStatic(MessageUtils.class)) {
      messages
          .when(() -> MessageUtils.message("user.logout.success"))
          .thenReturn("fixture-logout-success");
      handler.onLogoutSuccess(request, response, null);
    }
    var tree = json.readTree(response.getContentAsString());
    assertEquals(200, tree.get("code").asInt());
    assertEquals("fixture-logout-success", tree.get("msg").asString());
    assertEquals(2, tree.size());
    verify(tokens).getLoginUser(request);
    verifyNoMoreInteractions(tokens);
  }

  /**
   * The duplicate path uses Fastjson, so verify its real emitted body rather than only Java
   * getters.
   */
  @Test
  void duplicateSubmitKeepsErrorEnvelopeAndStopsHandler() throws Exception {
    var interceptor =
        new RepeatSubmitInterceptor() {
          /**
           * @param request fixture request @param annotation fixture policy @return synthetic
           *     duplicate result
           */
          @Override
          public boolean isRepeatSubmit(HttpServletRequest request, RepeatSubmit annotation) {
            return true;
          }
        };
    var target = new HandlerMethod(new Fixture(), Fixture.class.getMethod("submit"));
    var response = new MockHttpServletResponse();
    assertFalse(interceptor.preHandle(new MockHttpServletRequest(), response, target));
    var tree = json.readTree(response.getContentAsString());
    assertEquals(500, tree.get("code").asInt());
    assertEquals("fixture-duplicate", tree.get("msg").asString());
    assertEquals(2, tree.size());
    assertTrue(
        interceptor.preHandle(
            new MockHttpServletRequest(), new MockHttpServletResponse(), new Object()));
  }

  /** Service codes and existing generic errors must not become successful empty bodies. */
  @Test
  void globalBusinessAndPermissionErrorsKeepTheirCodes() {
    var handler = new GlobalExceptionHandler();
    var request = new MockHttpServletRequest("GET", "/fixture-private");
    var forbidden =
        handler.handleAccessDeniedException(new AccessDeniedException("fixture-denied"), request);
    assertEquals(403, forbidden.getCode());
    assertEquals("没有权限，请联系管理员授权", forbidden.getMsg());
    var service =
        handler.handleServiceException(new ServiceException("fixture-conflict", 409), request);
    assertEquals(409, service.getCode());
    assertEquals("fixture-conflict", service.getMsg());
    var defaultError =
        handler.handleServiceException(new ServiceException("fixture-failed"), request);
    assertEquals(500, defaultError.getCode());
    for (var result : List.of(forbidden, service, defaultError))
      assertFalse(json.valueToTree(result).has("data"));
  }

  /**
   * Unrecognized internal errors keep existing sanitized messages, not SQL or implementation
   * detail.
   */
  @Test
  void unexpectedErrorsStillHideInternalMessages() {
    var handler = new GlobalExceptionHandler();
    var request = new MockHttpServletRequest("GET", "/fixture-private");
    var runtime =
        handler.handleRuntimeException(
            new IllegalStateException("fixture-internal-detail"), request);
    assertEquals(500, runtime.getCode());
    assertEquals("系统暂时无法完成操作，请稍后重试或联系管理员。", runtime.getMsg());
    var checked = handler.handleException(new Exception("fixture-internal-detail"), request);
    assertEquals("操作失败", checked.getMsg());
    assertFalse(json.valueToTree(runtime).toString().contains("fixture-internal-detail"));
    var method =
        handler.handleHttpRequestMethodNotSupported(
            new HttpRequestMethodNotSupportedException("PATCH"), request);
    assertEquals(500, method.getCode());
    assertFalse(json.valueToTree(method).has("data"));
  }

  /** Both binding handlers retain their established field-error message and typed Void envelope. */
  @Test
  void validationErrorsKeepMessagesAndSpecificReturnTypes() throws Exception {
    var handler = new GlobalExceptionHandler();
    var binding = new BeanPropertyBindingResult(new Object(), "fixture");
    binding.addError(new ObjectError("fixture", "fixture-binding-message"));
    assertEquals(
        "fixture-binding-message",
        handler.handleBindException(new BindException(binding)).getMsg());
    var fields = new BeanPropertyBindingResult(new Object(), "fixture");
    fields.addError(new FieldError("fixture", "value", "fixture-field-message"));
    var parameter = new MethodParameter(Fixture.class.getMethod("validate", String.class), 0);
    var value =
        handler.handleMethodArgumentNotValidException(
            new MethodArgumentNotValidException(parameter, fields));
    assertEquals("fixture-field-message", value.getMsg());
    assertFalse(json.valueToTree(value).has("data"));
    assertEquals(
        ApiResult.class,
        GlobalExceptionHandler.class
            .getMethod(
                "handleMethodArgumentNotValidException", MethodArgumentNotValidException.class)
            .getReturnType());
  }

  /** MCP disconnects retain the no-body path via product AsyncDisconnectHandler SPI. */
  @Test
  void mcpDisconnectRemainsAVoidHandler() throws Exception {
    var handler = new GlobalExceptionHandler();
    ReflectionTestUtils.setField(
        handler, "asyncDisconnectHandlers", List.of(new McpAsyncDisconnectHandler()));
    assertDoesNotThrow(
        () ->
            handler.handleAsyncRequestNotUsableException(
                new AsyncRequestNotUsableException("fixture-disconnected"),
                new MockHttpServletRequest("POST", "/mcp")));
    assertEquals(
        void.class,
        GlobalExceptionHandler.class
            .getMethod(
                "handleAsyncRequestNotUsableException",
                AsyncRequestNotUsableException.class,
                HttpServletRequest.class)
            .getReturnType());
  }

  /** Synthetic endpoint metadata only; not exposed by a running application. */
  public static class Fixture {
    /** Fixture invocation target. */
    @RepeatSubmit(message = "fixture-duplicate")
    public void submit() {}

    /**
     * @param value synthetic validation parameter
     */
    public void validate(String value) {}
  }
}
