package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.domain.TreeSelect;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.service.*;
import com.twinkle.web.controller.system.SysMenuController;
import com.twinkle.web.controller.system.SysRoleController;
import com.twinkle.web.controller.system.SysUserController;
import com.twinkle.web.domain.assembler.SystemResponseAssembler;
import com.twinkle.web.domain.vo.*;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

/** System-management contracts at existing service seams; no Spring context/database/Redis. */
class SystemResponseContractTest {
  private final JsonMapper json = JsonMapper.builder().build();
  private final ISysUserService users = mock(ISysUserService.class);
  private final ISysRoleService roles = mock(ISysRoleService.class);
  private final ISysPostService posts = mock(ISysPostService.class);
  private final ISysDeptService depts = mock(ISysDeptService.class);
  private final SysUserController controller = new SysUserController();

  /** Configure the original service boundaries and a synthetic non-admin actor. */
  @BeforeEach
  void setup() {
    ReflectionTestUtils.setField(controller, "userService", users);
    ReflectionTestUtils.setField(controller, "roleService", roles);
    ReflectionTestUtils.setField(controller, "postService", posts);
    ReflectionTestUtils.setField(controller, "deptService", depts);
    var actor = new LoginUser(52L, 7L, user(52L), Set.of("fixture:read"), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  /** Clear synthetic authentication after each test. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  /**
   * @param id synthetic user ID @return synthetic user with secret fields for omission assertions
   */
  private SysUser user(long id) {
    var user = new SysUser();
    user.setUserId(id);
    user.setUserName("fixture-system");
    user.setPassword("synthetic-private-password");
    user.setHistoryPwd("synthetic-private-history");
    return user;
  }

  /**
   * @param id synthetic role ID @return fixture role with existing admin-role semantics
   */
  private SysRole role(long id) {
    var role = new SysRole();
    role.setRoleId(id);
    role.setRoleName("Fixture " + id);
    return role;
  }

  /** New-user mode must omit optional metadata, not fill data or IDs with fabricated values. */
  @Test
  void userCreateOptionsKeepTopLevelFieldsAndAdminRoleFilter() {
    when(roles.selectRoleAll()).thenReturn(List.of(role(1L), role(2L)));
    when(posts.selectPostAll()).thenReturn(List.of());
    var response = controller.getInfo(null);
    var tree = json.valueToTree(response);
    assertEquals(4, tree.size());
    assertEquals(1, tree.get("roles").size());
    assertEquals(2L, tree.get("roles").get(0).get("roleId").asLong());
    assertTrue(tree.get("posts").isArray());
    assertFalse(tree.has("data"));
    assertFalse(tree.has("roleIds"));
    assertFalse(tree.has("postIds"));
    verify(users).checkUserDataScope(null);
    verify(users, never()).selectUserById(any());
    verify(posts, never()).selectPostListByUserId(any());
  }

  /** Existing-user mode retains user data, selected IDs and the server's filtered role options. */
  @Test
  void userEditKeepsSelectedIdsAndCredentialOmission() throws Exception {
    var target = user(42L);
    target.setRoles(List.of(role(2L)));
    when(roles.selectRoleAll()).thenReturn(List.of(role(1L), role(2L)));
    when(posts.selectPostAll()).thenReturn(List.of());
    when(users.selectUserById(42L)).thenReturn(target);
    when(posts.selectPostListByUserId(42L)).thenReturn(List.of(8L));
    var response = controller.getInfo(42L);
    var tree = json.valueToTree(response);
    assertEquals(7, tree.size());
    assertEquals(42L, tree.get("data").get("userId").asLong());
    assertEquals(8L, tree.get("postIds").get(0).asLong());
    assertEquals(2L, tree.get("roleIds").get(0).asLong());
    var serialized = json.writeValueAsString(response);
    assertFalse(serialized.contains("synthetic-private"));
    assertFalse(serialized.contains("password"));
    assertFalse(serialized.contains("historyPwd"));
    var ordered = inOrder(users, roles, posts);
    ordered.verify(users).checkUserDataScope(42L);
    ordered.verify(roles).selectRoleAll();
    ordered.verify(posts).selectPostAll();
    ordered.verify(users).selectUserById(42L);
    ordered.verify(posts).selectPostListByUserId(42L);
  }

  /** The existing root-target exception is unchanged and still leaves empty selected-ID arrays. */
  @Test
  void rootTargetRetainsOriginalRoleOptions() {
    var target = user(1L);
    target.setRoles(List.of());
    when(roles.selectRoleAll()).thenReturn(List.of(role(1L), role(2L)));
    when(users.selectUserById(1L)).thenReturn(target);
    when(posts.selectPostAll()).thenReturn(List.of());
    when(posts.selectPostListByUserId(1L)).thenReturn(List.of());
    var response = controller.getInfo(1L);
    assertEquals(2, response.getRoles().size());
    assertTrue(response.getRoleIds().isEmpty());
    assertTrue(response.getPostIds().isEmpty());
  }

  /** A data-scope rejection must occur before any options or user details are read. */
  @Test
  void scopeFailureStillStopsBeforeOptionReads() {
    var failure = new ServiceException("fixture-denied", 403);
    doThrow(failure).when(users).checkUserDataScope(42L);
    assertSame(failure, assertThrows(ServiceException.class, () -> controller.getInfo(42L)));
    verifyNoInteractions(roles, posts);
    verify(users, never()).selectUserById(any());
  }

  /** Role-authorization lookup keeps user/roles at top level, including its old filtering rule. */
  @Test
  void userRoleLookupKeepsItsOriginalEnvelope() {
    when(users.selectUserById(42L)).thenReturn(user(42L));
    when(roles.selectRolesByUserId(42L)).thenReturn(List.of(role(1L), role(2L)));
    var tree = json.valueToTree(controller.authRole(42L));
    assertEquals(4, tree.size());
    assertTrue(tree.has("user"));
    assertFalse(tree.has("data"));
    assertEquals(1, tree.get("roles").size());
    var nullUser = json.valueToTree(SystemResponseAssembler.userRoles(null, List.of()));
    assertTrue(nullUser.get("user").isNull());
  }

  /**
   * Editing user details still strips password inputs before calling the existing write service.
   */
  @Test
  void userUpdateKeepsChecksAndPasswordStripping() {
    var target = user(42L);
    target.setDeptId(7L);
    target.setRoleIds(new Long[] {2L});
    when(users.checkUserNameUnique(target)).thenReturn(true);
    when(users.updateUser(target)).thenReturn(1);
    var result = controller.edit(target);
    assertEquals(200, result.getCode());
    assertFalse(json.valueToTree(result).has("data"));
    assertNull(target.getPassword());
    assertNull(target.getHistoryPwd());
    var ordered = inOrder(users, depts, roles);
    ordered.verify(users).checkUserAllowed(target);
    ordered.verify(users).checkUserDataScope(42L);
    ordered.verify(depts).checkDeptDataScope(7L);
    ordered.verify(roles).checkRoleDataScope(target.getRoleIds());
    ordered.verify(users).checkUserNameUnique(target);
    ordered.verify(users).updateUser(target);
  }

  /** No-update remains failure, never a successful empty response. */
  @Test
  void zeroAffectedRowsAndSelfDeleteRemainFailures() {
    var target = user(42L);
    when(users.checkUserNameUnique(target)).thenReturn(true);
    when(users.updateUser(target)).thenReturn(0);
    assertEquals(500, controller.edit(target).getCode());
    assertEquals(500, controller.remove(new Long[] {52L}).getCode());
    verify(users, never()).deleteUserByIds(any());
  }

  /** Checked-menu metadata does not become data or gain a different caller's source. */
  @Test
  void menuTreeUsesCurrentCallerAndKeepsTopLevelCheckedKeys() {
    var service = mock(ISysMenuService.class);
    var menus = new SysMenuController();
    ReflectionTestUtils.setField(menus, "menuService", service);
    when(service.selectMenuList(52L)).thenReturn(List.of());
    when(service.selectMenuListByRoleId(2L)).thenReturn(List.of(9L));
    when(service.buildMenuTreeSelect(List.of())).thenReturn(List.of(new TreeSelect()));
    var tree = json.valueToTree(menus.roleMenuTreeselect(2L));
    assertEquals(4, tree.size());
    assertEquals(9L, tree.get("checkedKeys").get(0).asLong());
    assertTrue(tree.get("menus").isArray());
    assertFalse(tree.has("data"));
    verify(service).selectMenuList(52L);
  }

  /** Department selection retains the original service calls and empty-array wire fields. */
  @Test
  void roleDepartmentTreeKeepsTopLevelArrays() {
    var service = mock(ISysDeptService.class);
    var roleController = new SysRoleController();
    ReflectionTestUtils.setField(roleController, "deptService", service);
    when(service.selectDeptListByRoleId(2L)).thenReturn(List.of());
    when(service.selectDeptTreeList(any())).thenReturn(List.of());
    var tree = json.valueToTree(roleController.deptTree(2L));
    assertEquals(4, tree.size());
    assertTrue(tree.get("checkedKeys").isArray());
    assertTrue(tree.get("depts").isArray());
    assertFalse(tree.has("data"));
  }

  /** Both original menu-deletion warnings must stay warnings and never attempt deletion. */
  @Test
  void menuDeletionWarningsKeepCodesAndAvoidMutation() {
    var service = mock(ISysMenuService.class);
    var menus = new SysMenuController();
    ReflectionTestUtils.setField(menus, "menuService", service);
    when(service.hasChildByMenuId(9L)).thenReturn(true);
    assertEquals(HttpStatus.WARN, menus.remove(9L).getCode());
    when(service.hasChildByMenuId(9L)).thenReturn(false);
    when(service.checkMenuExistRole(9L)).thenReturn(true);
    var warning = menus.remove(9L);
    assertEquals(HttpStatus.WARN, warning.getCode());
    assertEquals("菜单已分配,不允许删除", warning.getMsg());
    assertFalse(json.valueToTree(warning).has("data"));
    verify(service, never()).deleteMenuById(any());
  }

  /** Swagger resolves inherited data and concrete arrays instead of an arbitrary-key map. */
  @Test
  void schemaIncludesEverySpecialTopLevelField() {
    for (var type :
        List.of(
            UserEditorResponse.class,
            UserRoleResponse.class,
            RoleMenuResponse.class,
            RoleDeptResponse.class)) {
      Schema<?> schema = ModelConverters.getInstance().readAll(type).get(type.getSimpleName());
      assertNotNull(schema.getProperties().get("code"));
      assertNotNull(schema.getProperties().get("msg"));
      assertNull(schema.getAdditionalProperties());
    }
    Schema<?> editor =
        ModelConverters.getInstance().readAll(UserEditorResponse.class).get("UserEditorResponse");
    assertTrue(editor.getProperties().get("data").get$ref().endsWith("SysUser"));
    for (String field : List.of("roles", "posts", "postIds", "roleIds")) {
      assertEquals("array", editor.getProperties().get(field).getType());
      assertNotNull(editor.getProperties().get(field).getItems());
    }
    Schema<?> menus =
        ModelConverters.getInstance().readAll(RoleMenuResponse.class).get("RoleMenuResponse");
    assertEquals("array", menus.getProperties().get("checkedKeys").getType());
    assertEquals("array", menus.getProperties().get("menus").getType());
    Schema<?> departments =
        ModelConverters.getInstance().readAll(RoleDeptResponse.class).get("RoleDeptResponse");
    assertEquals("array", departments.getProperties().get("depts").getType());
  }
}
