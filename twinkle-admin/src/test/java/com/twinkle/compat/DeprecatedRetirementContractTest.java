package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.activiti.appservice.WorkflowEntryAppService;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.ApprovalInfoDTO;
import com.twinkle.activiti.domain.dto.StartWorkflowDTO;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** Guard removal, identity boundaries and immutable schema resources without starting services. */
class DeprecatedRetirementContractTest {
  /** No synthetic identity is allowed to survive this fixture. */
  @AfterEach
  void clearIdentity() {
    SecurityContextHolder.clearContext();
  }

  /** Removed compatibility classes must not survive in reactor or packaged dependencies. */
  @Test
  void retiredClassesAreAbsent() {
    for (String name :
        List.of(
            "com.twinkle.common.util.BizPriceUtils",
            "com.twinkle.common.util.StringSimilarityUtil",
            "com.twinkle.common.async.AsyncManager",
            "com.twinkle.common.utils.concurrent.AsyncTaskExecutor",
            "com.twinkle.common.utils.concurrent.AsyncSecurityExecutor",
            "com.twinkle.activiti.controller.TaskController",
            "com.twinkle.activiti.service.IActTaskService",
            "com.twinkle.activiti.service.IActWorkflowFormDataService",
            "com.twinkle.activiti.service.IFormHistoryDataService",
            "com.twinkle.activiti.service.impl.ActTaskServiceImpl",
            "com.twinkle.activiti.service.impl.ActWorkflowFormDataServiceImpl",
            "com.twinkle.activiti.service.impl.FormHistoryDataServiceImpl",
            "com.twinkle.activiti.domain.ActWorkflowFormData",
            "com.twinkle.activiti.domain.dto.ActTaskDTO",
            "com.twinkle.activiti.domain.dto.ActWorkflowFormDataDTO",
            "com.twinkle.activiti.domain.dto.HistoryDataDTO",
            "com.twinkle.activiti.domain.dto.HistoryFormDataDTO",
            "com.twinkle.activiti.mapper.ActWorkflowFormDataMapper",
            "com.twinkle.system.service.ISysUserDingtalkService",
            "com.twinkle.system.service.impl.SysUserDingtalkServiceImpl",
            "com.twinkle.system.mapper.SysUserDingtalkMapper",
            "com.twinkle.system.domain.SysUserDingtalk",
            "com.twinkle.system.service.DingTalkUserService",
            "com.twinkle.system.domain.dto.dingtalk.DingtalkUser",
            "com.twinkle.system.domain.dto.dingtalk.DingtalkDepartment",
            "com.twinkle.system.domain.dto.dingtalk.UserRequest",
            "com.twinkle.system.domain.dto.dingtalk.DepartmentRequest")) {
      assertThrows(
          ClassNotFoundException.class,
          () -> Class.forName(name, false, getClass().getClassLoader()),
          name);
    }
  }

  /** Retired mapper resources must not retain a bean/type dependency on removed entities. */
  @Test
  void retiredMapperResourcesAreAbsent() {
    assertNull(
        getClass().getClassLoader().getResource("mapper/activiti/ActWorkflowFormDataMapper.xml"));
    assertNull(getClass().getClassLoader().getResource("mapper/system/SysUserDingtalkMapper.xml"));
  }

  /**
   * Source retirement cannot silently drop historic tables from the tip complete install snapshot.
   */
  @Test
  void historicSchemaResourcesAreStillPresent() throws Exception {
    try (var input =
        getClass().getClassLoader().getResourceAsStream("db/install/B28__twinkle_install.sql")) {
      assertNotNull(input);
      String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);
      assertTrue(sql.contains("CREATE TABLE `act_workflow_formdata`"));
      assertTrue(sql.contains("CREATE TABLE `sys_user_dingtalk`"));
    }
  }

  /** Unknown client identity keys never become fields or override the server's approval actor. */
  @Test
  void retiredIdentityFieldsCannotImpersonateCurrentActor() {
    Set<String> start =
        Arrays.stream(StartWorkflowDTO.class.getDeclaredFields())
            .map(java.lang.reflect.Field::getName)
            .collect(Collectors.toSet());
    Set<String> approval2 =
        Arrays.stream(ApprovalInfo2DTO.class.getDeclaredFields())
            .map(java.lang.reflect.Field::getName)
            .collect(Collectors.toSet());
    Set<String> approval =
        Arrays.stream(ApprovalInfoDTO.class.getDeclaredFields())
            .map(java.lang.reflect.Field::getName)
            .collect(Collectors.toSet());
    Set<String> forgeable =
        Set.of(
            "assignee",
            "approverId",
            "approverName",
            "applicant",
            "applicantName",
            "applicantId",
            "applyDept");
    assertTrue(
        java.util.Collections.disjoint(
            start, Set.of("applicant", "applicantName", "applicantId", "applyDept")));
    assertTrue(
        java.util.Collections.disjoint(
            approval2, Set.of("assignee", "approverId", "approverName")));
    assertTrue(java.util.Collections.disjoint(approval, forgeable));
    // Even under permissive unknown-property parsing these keys have no writable identity target.
    var mapper =
        JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
    var request =
        mapper.readValue(
            "{\"bizId\":42,\"bizModel\":\"biz_application\",\"state\":1,\"assignee\":\"forged\",\"approverId\":1,\"approverName\":\"forged\"}",
            ApprovalInfo2DTO.class);
    var user = new SysUser();
    user.setUserId(42L);
    user.setUserName("fixture-actor");
    var login = new LoginUser(42L, 7L, user, Set.of("fixture:approve"), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(login, null, List.of()));
    var internal = request.toApprovalInfoDTO();
    assertEquals(1, internal.getState());
    assertEquals("fixture-actor", com.twinkle.common.utils.SecurityUtils.getUsername());
    assertFalse(mapper.writeValueAsString(request).contains("forged"));
    assertFalse(mapper.writeValueAsString(internal).contains("forged"));
  }

  /** Only the legacy dynamic form is retired; current workflow entry and real templates remain. */
  @Test
  void currentBusinessWorkflowContractRemains() throws Exception {
    assertNotNull(WorkflowEntryAppService.class.getMethod("approval", ApprovalInfo2DTO.class));
    for (String file :
        List.of(
            "twinkle-application.bpmn20.xml",
            "twinkle-application-multi.bpmn20.xml",
            "twinkle-biz-example-onboarding.bpmn20.xml")) {
      assertNotNull(getClass().getClassLoader().getResource("processes/" + file), file);
    }
    assertNotNull(
        com.twinkle.common.server.OSSService.class.getMethod(
            "openObjectStream", String.class, String.class));
    assertThrows(
        NoSuchMethodException.class,
        () ->
            com.twinkle.common.server.OSSService.class.getMethod(
                "getObject", String.class, String.class));
  }
}
