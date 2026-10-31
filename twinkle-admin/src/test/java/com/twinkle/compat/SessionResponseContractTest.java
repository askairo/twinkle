package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.google.code.kaptcha.Producer;
import com.twinkle.common.constant.Constants;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginBody;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.framework.web.service.SysLoginService;
import com.twinkle.system.service.ISysConfigService;
import com.twinkle.web.controller.appService.SysLoginAppService;
import com.twinkle.web.controller.common.CaptchaController;
import com.twinkle.web.controller.system.SysLoginController;
import com.twinkle.web.domain.assembler.SessionResponseAssembler;
import com.twinkle.web.domain.vo.*;
import com.twinkle.workbench.domain.assembler.PersonalTodoAssembler;
import io.swagger.v3.core.converter.ModelConverters;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

/**
 * Pure JSON/controller-seam checks: no application context, external services or real credentials.
 */
class SessionResponseContractTest {
  private final JsonMapper json = JsonMapper.builder().build();

  /**
   * @return minimal synthetic user; secrets verify that wrapping cannot re-expose passwords
   */
  private SysUser user() {
    var user = new SysUser();
    user.setUserId(52L);
    user.setUserName("fixture-response");
    user.setPassword("synthetic-password");
    user.setHistoryPwd("synthetic-history");
    return user;
  }

  /** Thread-local authentication must not outlive each fixture. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  /** Old snake-case password flag and credential omission rules are exact wire requirements. */
  @Test
  void loginPreservesExistingTopLevelKeys() throws Exception {
    var payload = new LoginPayloadVO("synthetic-token", true);
    var tree = json.valueToTree(SessionResponseAssembler.login(payload, "操作成功"));
    assertEquals(4, tree.size());
    assertEquals(200, tree.get("code").asInt());
    assertEquals("synthetic-token", tree.get(Constants.TOKEN).asString());
    assertTrue(tree.get(Constants.PWD_EXPIRE).asBoolean());
    assertFalse(tree.has("pwdExpire"));
    assertFalse(tree.has("data"));
    assertFalse(payload.toString().contains("synthetic-token"));
    assertFalse(
        SessionResponseAssembler.login(payload, "操作成功").toString().contains("synthetic-token"));
  }

  /** Password failure never invents credential fields; success preserves its original message. */
  @Test
  void passwordChangeHasNoCredentialBearingErrorBody() {
    var failure = json.valueToTree(SessionResponseAssembler.loginFailure("旧密码错误"));
    assertEquals(2, failure.size());
    assertEquals(500, failure.get("code").asInt());
    assertFalse(failure.has(Constants.TOKEN));
    assertFalse(failure.has(Constants.PWD_EXPIRE));
    var success =
        SessionResponseAssembler.login(new LoginPayloadVO("synthetic-token", false), "修改密码成功");
    assertEquals("修改密码成功", success.getMsg());
  }

  /** Disabled captcha omits challenge and failure is still the original two-field shape. */
  @Test
  void captchaPreservesDisabledEnabledAndFailureShapes() {
    var disabled = json.valueToTree(SessionResponseAssembler.captcha(false, null, null));
    assertEquals(3, disabled.size());
    assertFalse(disabled.get("captchaEnabled").asBoolean());
    assertFalse(disabled.has("img"));
    assertFalse(disabled.has("uuid"));
    var enabled =
        json.valueToTree(SessionResponseAssembler.captcha(true, "fixture-id", "fixture-image"));
    assertEquals(5, enabled.size());
    assertEquals("fixture-id", enabled.get("uuid").asString());
    assertEquals("fixture-image", enabled.get("img").asString());
    var failed = json.valueToTree(SessionResponseAssembler.captchaFailure("fixture-failure"));
    assertEquals(2, failed.size());
    assertFalse(failed.has("captchaEnabled"));
    var nullMessage = json.valueToTree(SessionResponseAssembler.captchaFailure(null));
    assertEquals(2, nullMessage.size());
    assertTrue(nullMessage.has("msg"));
    assertTrue(nullMessage.get("msg").isNull());
  }

  /** Disabled captcha must not acquire image generation or Redis side effects. */
  @Test
  void disabledCaptchaControllerReturnsBeforeImageGeneration() throws Exception {
    var config = mock(ISysConfigService.class);
    var producer = mock(Producer.class);
    var controller = new CaptchaController();
    ReflectionTestUtils.setField(controller, "configService", config);
    ReflectionTestUtils.setField(controller, "captchaProducer", producer);
    when(config.selectCaptchaEnabled()).thenReturn(false);
    assertFalse(controller.getCode(new MockHttpServletResponse()).getCaptchaEnabled());
    verifyNoInteractions(producer);
  }

  /**
   * Existing null fields remain null; optional workbench declaration remains absent when disabled.
   */
  @Test
  void infoPreservesFieldsAndDoesNotExposePasswords() throws Exception {
    var response =
        SessionResponseAssembler.info(user(), Set.of("role"), Set.of("post"), Set.of("read"), null);
    var tree = json.valueToTree(response);
    assertTrue(tree.has("platformStores"));
    assertTrue(tree.get("platformStores").isNull());
    assertTrue(tree.has("columnPermissions"));
    assertFalse(tree.has("personalWorkbench"));
    assertEquals("fixture-response", tree.get("user").get("userName").asString());
    var serialized = json.writeValueAsString(response);
    assertFalse(serialized.contains("synthetic-password"));
    assertFalse(serialized.contains("synthetic-history"));
    assertFalse(serialized.contains("password"));
    assertFalse(serialized.contains("historyPwd"));
    response.setPersonalWorkbench(PersonalTodoAssembler.capabilities());
    var caps = json.valueToTree(response).get("personalWorkbench");
    assertEquals(2, caps.get("version").asInt());
    assertTrue(caps.get("documentTotal").asBoolean());
    assertEquals("personal-actions", caps.get("mode").asString());
  }

  /** Profiles retain data while avatar uses its original top-level path. */
  @Test
  void profileAndAvatarKeepOriginalFieldPositions() {
    var profile =
        json.valueToTree(SessionResponseAssembler.profile(user(), "role-group", "post-group"));
    assertEquals("fixture-response", profile.get("data").get("userName").asString());
    assertEquals("role-group", profile.get("roleGroup").asString());
    assertEquals("post-group", profile.get("postGroup").asString());
    assertFalse(profile.has("user"));
    var avatar =
        json.valueToTree(SessionResponseAssembler.avatar("/oss/getObject?fileId=fixture-file"));
    assertEquals(3, avatar.size());
    assertFalse(avatar.has("data"));
    assertEquals("/oss/getObject?fileId=fixture-file", avatar.get("imgUrl").asString());
    assertEquals(
        2, json.valueToTree(SessionResponseAssembler.avatarFailure("fixture-failure")).size());
  }

  /** AppService issues business payload only; Controller owns the response envelope. */
  @Test
  void loginApplicationAndControllerKeepTheAuthenticationBoundary() {
    var service = mock(SysLoginService.class);
    var app = new SysLoginAppService();
    ReflectionTestUtils.setField(app, "loginService", service);
    var body = new LoginBody();
    body.setUsername("fixture-response");
    body.setPassword("synthetic-password");
    when(service.login("fixture-response", "synthetic-password", null, null))
        .thenReturn("synthetic-token");
    when(service.isPwdExpire("fixture-response")).thenReturn(true);
    var controller = new SysLoginController();
    ReflectionTestUtils.setField(controller, "loginAppService", app);
    var response = controller.login(body);
    assertEquals("synthetic-token", response.getToken());
    assertTrue(response.getPwdExpire());
    verify(service).login("fixture-response", "synthetic-password", null, null);
    verify(service).isPwdExpire("fixture-response");
  }

  /** The enabled/disabled getInfo path is checked without contacting its dependency beans. */
  @Test
  void optionalWorkbenchControllerStillWorksWithoutBusinessBean() {
    var user = user();
    var login = new LoginUser(52L, 7L, user, Set.of("read"), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(login, null, List.of()));
    var permissions = mock(com.twinkle.framework.web.service.SysPermissionService.class);
    when(permissions.getRolePermission(user)).thenReturn(Set.of("role"));
    when(permissions.getMenuPermission(user)).thenReturn(Set.of("read"));
    var controller = new SysLoginController();
    ReflectionTestUtils.setField(controller, "permissionService", permissions);
    var response = controller.getInfo();
    assertEquals(Set.of("read"), response.getPermissions());
    assertNull(response.getPersonalWorkbench());
    assertEquals(Set.of(), response.getPosts());
  }

  /**
   * Swagger must resolve inherited envelope plus explicit endpoint fields, not an arbitrary map.
   */
  @Test
  void schemasDescribeEndpointFieldsAndConcreteUserPayload() {
    var login = ModelConverters.getInstance().readAll(LoginResponse.class).get("LoginResponse");
    assertNotNull(login);
    assertNotNull(login.getProperties().get("code"));
    assertNotNull(login.getProperties().get(Constants.TOKEN));
    assertNotNull(login.getProperties().get(Constants.PWD_EXPIRE));
    var info =
        ModelConverters.getInstance().readAll(SessionInfoResponse.class).get("SessionInfoResponse");
    assertNotNull(info.getProperties().get("user"));
    assertNotNull(info.getProperties().get("personalWorkbench"));
    var profile =
        ModelConverters.getInstance().readAll(ProfileResponse.class).get("ProfileResponse");
    assertNotNull(profile.getProperties().get("data"));
    assertNotNull(profile.getProperties().get("roleGroup"));
    var captcha =
        ModelConverters.getInstance().readAll(CaptchaResponse.class).get("CaptchaResponse");
    assertNotNull(captcha.getProperties().get("captchaEnabled"));
    assertNotNull(captcha.getProperties().get("uuid"));
  }
}
