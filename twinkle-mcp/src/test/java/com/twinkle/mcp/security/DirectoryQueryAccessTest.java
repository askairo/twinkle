package com.twinkle.mcp.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.appservice.DirectoryQueryAppService;
import com.twinkle.system.service.ISysDeptService;
import com.twinkle.system.service.ISysRoleService;
import com.twinkle.system.service.ISysUserService;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class DirectoryQueryAccessTest {
  private final ISysUserService users = mock(ISysUserService.class);
  private final ISysDeptService depts = mock(ISysDeptService.class);
  private final ISysRoleService roles = mock(ISysRoleService.class);
  private final DirectoryQueryAppService service =
      new DirectoryQueryAppService(users, depts, roles);

  /**
   * @param permissions synthetic existing menu permissions
   */
  private void login(String... permissions) {
    var user = new LoginUser();
    user.setUserId(9L);
    user.setPermissions(Set.of(permissions));
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
  }

  /** Clear fixture request-local identity and pagination. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
    PageHelper.clearPage();
  }

  /** Authentication and the corresponding menu permission are required before any query. */
  @Test
  void deniesAnonymousAndMissingPermissions() {
    assertThrows(ServiceException.class, () -> service.searchUsers(null, null, null, null));
    login();
    assertThrows(AccessDeniedException.class, () -> service.searchUsers(null, null, null, null));
    assertThrows(AccessDeniedException.class, () -> service.listDepartments(null, null));
    assertThrows(AccessDeniedException.class, () -> service.listRoles(null, null));
    verifyNoInteractions(users, depts, roles);
  }

  /** A user-list permission never grants role-list permission. */
  @Test
  void permissionIsSpecificToDirectoryKind() {
    login("system:user:list");
    assertThrows(AccessDeniedException.class, () -> service.listRoles(null, null));
    verifyNoInteractions(roles);
  }

  /** Real service/data-scope query stays bounded and pagination state is always cleared. */
  @Test
  void userViewIsMinimalAndQueryIsBounded() {
    login("system:user:list");
    var entity = new SysUser();
    entity.setUserId(12L);
    entity.setUserName("fixture");
    entity.setPassword("synthetic-sensitive");
    when(users.selectUserList(any()))
        .thenAnswer(
            invocation -> {
              assertEquals(100, PageHelper.getLocalPage().getPageSize());
              assertEquals(1, PageHelper.getLocalPage().getPageNum());
              assertEquals("fixture", ((SysUser) invocation.getArgument(0)).getUserName());
              return List.of(entity);
            });
    var result = service.searchUsers(null, " fixture ", null, null);
    assertEquals(12L, result.getFirst().userId());
    assertNull(PageHelper.getLocalPage());
    assertEquals(
        List.of("userId", "userName", "nickName", "deptId", "status"),
        java.util.Arrays.stream(result.getFirst().getClass().getRecordComponents())
            .map(component -> component.getName())
            .toList());
  }

  /** Exceptions do not leave a bound for the next database query on a reused worker. */
  @Test
  void paginationIsClearedOnQueryFailure() {
    login("system:user:list");
    when(users.selectUserList(any())).thenThrow(new IllegalStateException("synthetic"));
    assertThrows(IllegalStateException.class, () -> service.searchUsers(null, null, null, null));
    assertNull(PageHelper.getLocalPage());
  }

  /** Oversized search input is rejected before reaching services. */
  @Test
  void rejectsOversizedKeywords() {
    login("system:user:list");
    assertThrows(
        IllegalArgumentException.class,
        () -> service.searchUsers(null, "x".repeat(65), null, null));
    verifyNoInteractions(users);
    assertNull(PageHelper.getLocalPage());
  }
}
