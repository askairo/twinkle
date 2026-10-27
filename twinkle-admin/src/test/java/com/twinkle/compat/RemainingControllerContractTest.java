package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.domain.model.RegisterBody;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.framework.web.service.SysRegisterService;
import com.twinkle.quartz.controller.SysJobController;
import com.twinkle.quartz.controller.SysJobLogController;
import com.twinkle.quartz.domain.SysJob;
import com.twinkle.quartz.service.ISysJobService;
import com.twinkle.quartz.service.ISysJobLogService;
import com.twinkle.system.domain.SysNotice;
import com.twinkle.system.domain.SysPost;
import com.twinkle.system.service.*;
import com.twinkle.web.controller.monitor.*;
import com.twinkle.web.controller.system.*;
import com.twinkle.activiti.controller.ActivitiHistoryController;
import com.twinkle.activiti.controller.ProcessDefinitionController;
import com.twinkle.common.controller.ExchangeRateController;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

/** Existing service seams only: no actual cache deletion, scheduler execution, database or host inspection. */
class RemainingControllerContractTest {
  private final JsonMapper json = JsonMapper.builder().build();

  /** Use synthetic authentication for the original audit stamping paths. */
  @BeforeEach void login() {
    var user = new SysUser(); user.setUserId(52L); user.setUserName("fixture-admin");
    var actor = new LoginUser(52L, 7L, user, Set.of(), List.of());
    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  /** Remove synthetic authentication after each case. */
  @AfterEach void clear() { SecurityContextHolder.clearContext(); }

  /** Existing String overload endpoints deliberately keep their values in msg, including null/empty. */
  @Test void configStringsKeepLegacyMessagePlacement() {
    var service = mock(ISysConfigService.class);
    var controller = new SysConfigController();
    ReflectionTestUtils.setField(controller, "configService", service);
    for (String text : new String[] {"fixture-value", "", null}) {
      when(service.selectConfigByKey("fixture-key")).thenReturn(text);
      var result = json.valueToTree(controller.getConfigKey("fixture-key"));
      assertEquals(200, result.get("code").asInt());
      assertEquals(2, result.size());
      assertTrue(result.has("msg"));
      if (text == null) assertTrue(result.get("msg").isNull());
      else assertEquals(text, result.get("msg").asString());
    }
  }

  /** Generated codes historically use msg; this type migration cannot silently change that protocol. */
  @Test void generatedCodeKeepsMessagePlacement() {
    var service = mock(ISysCodeService.class);
    var controller = new SysCodeController();
    ReflectionTestUtils.setField(controller, "sysCodeService", service);
    when(service.generateCode("fixture-rule")).thenReturn("FIXTURE-001");
    var result = json.valueToTree(controller.generateCode("fixture-rule"));
    assertEquals("FIXTURE-001", result.get("msg").asString());
    assertFalse(result.has("data"));
    verify(service).generateCode("fixture-rule");
  }

  /** A missing dictionary keeps the established successful empty-array response. */
  @Test void missingDictionaryRemainsAnEmptyArray() {
    var service = mock(ISysDictTypeService.class);
    var controller = new SysDictDataController();
    ReflectionTestUtils.setField(controller, "dictTypeService", service);
    when(service.selectDictDataByType("fixture-type")).thenReturn(null);
    var tree = json.valueToTree(controller.dictType("fixture-type"));
    assertEquals(200, tree.get("code").asInt());
    assertTrue(tree.get("data").isArray());
    assertEquals(0, tree.get("data").size());
  }

  /** Department warnings still stop before deletion or scope/write calls. */
  @Test void departmentDeletionWarningsDoNotWrite() {
    var service = mock(ISysDeptService.class);
    var controller = new SysDeptController();
    ReflectionTestUtils.setField(controller, "deptService", service);
    when(service.hasChildByDeptId(9L)).thenReturn(true);
    assertEquals(HttpStatus.WARN, controller.remove(9L).getCode());
    when(service.hasChildByDeptId(9L)).thenReturn(false);
    when(service.checkDeptExistUser(9L)).thenReturn(true);
    assertEquals(HttpStatus.WARN, controller.remove(9L).getCode());
    verify(service, never()).deleteDeptById(any());
    verify(service, never()).checkDeptDataScope(any());
  }

  /** A normal department lookup retains the original scope-before-read order. */
  @Test void departmentDetailChecksScopeFirst() {
    var service = mock(ISysDeptService.class);
    var controller = new SysDeptController();
    ReflectionTestUtils.setField(controller, "deptService", service);
    when(service.selectDeptById(9L)).thenReturn(new SysDept());
    assertNotNull(controller.getInfo(9L).getData());
    var ordered = inOrder(service);
    ordered.verify(service).checkDeptDataScope(9L);
    ordered.verify(service).selectDeptById(9L);
  }

  /** Registration's disabled gate still stops before its service is invoked. */
  @Test void disabledRegistrationCannotReachTheWriteService() {
    var config = mock(ISysConfigService.class);
    var registration = mock(SysRegisterService.class);
    var controller = new SysRegisterController();
    ReflectionTestUtils.setField(controller, "configService", config);
    ReflectionTestUtils.setField(controller, "registerService", registration);
    when(config.selectConfigByKey("sys.account.registerUser")).thenReturn("false");
    assertEquals(500, controller.register(new RegisterBody()).getCode());
    verifyNoInteractions(registration);
  }

  /** Registration keeps its existing empty-message success and nonempty-message failure mapping. */
  @Test void registrationResultsDoNotInventPayloads() {
    var config = mock(ISysConfigService.class);
    var service = mock(SysRegisterService.class);
    var controller = new SysRegisterController();
    ReflectionTestUtils.setField(controller, "configService", config);
    ReflectionTestUtils.setField(controller, "registerService", service);
    when(config.selectConfigByKey("sys.account.registerUser")).thenReturn("true");
    when(service.register(any())).thenReturn("");
    assertEquals(200, controller.register(new RegisterBody()).getCode());
    when(service.register(any())).thenReturn("fixture-registration-denied");
    var failure = controller.register(new RegisterBody());
    assertEquals(500, failure.getCode());
    assertEquals("fixture-registration-denied", failure.getMsg());
    assertFalse(json.valueToTree(failure).has("data"));
  }

  /** Log deletion still distinguishes zero affected rows from positive deletion counts. */
  @Test void monitoringDeleteRetainsAffectedRowsSemantics() {
    var service = mock(ISysOperLogService.class);
    var controller = new SysOperlogController();
    ReflectionTestUtils.setField(controller, "operLogService", service);
    var ids = new Long[] {9L};
    when(service.deleteOperLogByIds(ids)).thenReturn(0);
    assertEquals(500, controller.remove(ids).getCode());
    when(service.deleteOperLogByIds(ids)).thenReturn(1);
    assertEquals(200, controller.remove(ids).getCode());
    assertFalse(json.valueToTree(controller.clean()).has("data"));
    verify(service).cleanOperLog();
  }

  /** Force logout keeps its exact single-key behavior; the mock never contacts Redis. */
  @Test void onlineLogoutKeepsItsCacheKeyAndEmptyResponse() {
    var cache = mock(RedisCache.class);
    var controller = new SysUserOnlineController();
    ReflectionTestUtils.setField(controller, "redisCache", cache);
    var result = controller.forceLogout("fixture-session");
    assertEquals(200, result.getCode());
    assertFalse(json.valueToTree(result).has("data"));
    verify(cache).deleteObject(CacheConstants.LOGIN_TOKEN_KEY + "fixture-session");
    verifyNoMoreInteractions(cache);
  }

  /** Existing post uniqueness failures never call its write method. */
  @Test void duplicatePostStillStopsBeforeInsert() {
    var service = mock(ISysPostService.class);
    var controller = new SysPostController();
    ReflectionTestUtils.setField(controller, "postService", service);
    var post = new SysPost(); post.setPostName("Fixture");
    when(service.checkPostNameUnique(post)).thenReturn(false);
    assertEquals(500, controller.add(post).getCode());
    verify(service, never()).insertPost(any());
  }

  /** Notice updates preserve actor stamping and do not return a fabricated Integer data field. */
  @Test void noticeUpdateKeepsActorAndVoidResponse() {
    var service = mock(ISysNoticeService.class);
    var controller = new SysNoticeController();
    ReflectionTestUtils.setField(controller, "noticeService", service);
    var notice = new SysNotice();
    when(service.updateNotice(notice)).thenReturn(1);
    var response = controller.edit(notice);
    assertEquals("fixture-admin", notice.getUpdateBy());
    assertEquals(200, response.getCode());
    assertFalse(json.valueToTree(response).has("data"));
  }

  /** Scheduler target validation remains intact; forbidden targets never reach the scheduler service. */
  @Test void schedulerValidationStillRejectsUnsafeTargets() throws Exception {
    var service = mock(ISysJobService.class);
    var controller = new SysJobController();
    ReflectionTestUtils.setField(controller, "jobService", service);
    for (String target : List.of("rmi:fixture", "ldap:fixture", "ldaps:fixture", "http://example.invalid/fixture", "https://example.invalid/fixture")) {
      var job = new SysJob(); job.setJobName("Fixture"); job.setCronExpression("0 0 0 * * ?"); job.setInvokeTarget(target);
      assertEquals(500, controller.add(job).getCode());
      assertEquals(500, controller.edit(job).getCode());
    }
    verifyNoInteractions(service);
  }

  /** Missing scheduler executions stay failures; successful mock execution has no payload. */
  @Test void schedulerRunKeepsBooleanResultSemantics() throws Exception {
    var service = mock(ISysJobService.class);
    var controller = new SysJobController();
    ReflectionTestUtils.setField(controller, "jobService", service);
    var job = new SysJob();
    when(service.run(job)).thenReturn(false);
    assertEquals(500, controller.run(job).getCode());
    when(service.run(job)).thenReturn(true);
    var success = controller.run(job);
    assertEquals(200, success.getCode());
    assertFalse(json.valueToTree(success).has("data"));
  }

  /** All migrated JSON signatures explicitly identify a payload type; void streams/pages stay untouched. */
  @Test void migratedControllerSignaturesAreTyped() {
    for (var type : List.of(SysConfigController.class, SysDeptController.class, SysDictDataController.class,
        SysDictTypeController.class, SysPostController.class, SysNoticeController.class, SysRegisterController.class,
        SysCodeController.class, ServerController.class, SysLogininforController.class, SysOperlogController.class,
        SysUserOnlineController.class, SysJobController.class, SysJobLogController.class,
        ActivitiHistoryController.class, ProcessDefinitionController.class, ExchangeRateController.class)) {
      int jsonMethods = 0;
      for (var method : type.getDeclaredMethods()) {
        if (method.getReturnType() == AjaxResultNew.class) {
          jsonMethods++;
          assertInstanceOf(ParameterizedType.class, method.getGenericReturnType(), method.toString());
          var payload = ((ParameterizedType) method.getGenericReturnType()).getActualTypeArguments()[0];
          assertNotEquals(Object.class, payload, method.toString());
        }
        assertNotEquals("com.twinkle.common.core.domain.AjaxResult", method.getReturnType().getName());
      }
      assertTrue(jsonMethods > 0, type.getName());
    }
  }
}
