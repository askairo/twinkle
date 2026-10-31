package com.twinkle.activiti.appservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.core.domain.entity.SysDictData;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.appservice.DictionaryReferenceAppService;
import com.twinkle.system.appservice.UserReferenceAppService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * P-workflow-role-dict: blank/missing role dict must fail; unique non-blank active account passes.
 */
@ExtendWith(MockitoExtension.class)
class WorkflowRoleAppServiceTest {
  @Mock DictionaryReferenceAppService dictionaries;
  @Mock UserReferenceAppService users;
  @InjectMocks WorkflowRoleAppService roles;

  private static SysDictData row(String label, String value) {
    SysDictData d = new SysDictData();
    d.setDictLabel(label);
    d.setDictValue(value);
    return d;
  }

  @Test
  void blankDictValueFailsWithConfigHint() {
    when(dictionaries.entries("workflow_role"))
        .thenReturn(
            List.of(row("bizExample_review_role", ""), row("bizExample_approve_role", "admin")));
    ServiceException ex =
        assertThrows(ServiceException.class, () -> roles.requireRoles("bizExample_review_role"));
    assertTrue(ex.getMessage().contains("bizExample_review_role"));
    assertTrue(ex.getMessage().contains("工作流角色字典"));
  }

  @Test
  void seededUniqueAssigneeResolvesActiveUsername() {
    when(dictionaries.entries("workflow_role"))
        .thenReturn(
            List.of(
                row("bizExample_review_role", "admin"), row("bizExample_approve_role", "admin")));
    SysUser admin = new SysUser();
    admin.setUserName("admin");
    when(users.requireActive("admin")).thenReturn(admin);
    Map<String, Object> vars =
        roles.requireRoles("bizExample_review_role", "bizExample_approve_role");
    assertEquals("admin", vars.get("bizExample_review_role"));
    assertEquals("admin", vars.get("bizExample_approve_role"));
    verify(users, times(2)).requireActive("admin");
  }
}
