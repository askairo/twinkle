package com.twinkle.system.appservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.domain.dto.PersonPickerQueryDTO;
import com.twinkle.system.domain.vo.PersonCandidateVO;
import com.twinkle.system.service.ISysUserService;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/** 选人 AppService：启停用、关键词边界、字段白名单、登录门禁；不启动 Spring。 */
class PersonPickerAppServiceTest {
  private final ISysUserService users = mock(ISysUserService.class);
  private final PersonPickerAppService app = new PersonPickerAppService(users);

  @AfterEach
  void clearPage() {
    PageHelper.clearPage();
    reset(users);
  }

  @Test
  void searchRequiresLogin() {
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(SecurityUtils::requireLoginUser).thenThrow(new ServiceException("未登录", 401));
      assertThrows(ServiceException.class, () -> app.search(new PersonPickerQueryDTO()));
      verifyNoInteractions(users);
    }
  }

  @Test
  void searchReturnsOnlyWhitelistedFieldsAndActiveUsers() throws Exception {
    SysUser active = user(1L, "alice", "Alice", "0");
    // poison sensitive fields — assembler must not copy them
    active.setPhonenumber("13800000000");
    active.setEmail("alice@example.invalid");
    active.setPassword("secret-hash");
    when(users.searchActiveByKeyword("ali")).thenReturn(List.of(active));
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(SecurityUtils::requireLoginUser).thenReturn(login());
      List<PersonCandidateVO> rows = app.search(query("ali", 20));
      assertEquals(1, rows.size());
      PersonCandidateVO row = rows.get(0);
      assertEquals(1L, row.getUserId());
      assertEquals("alice", row.getUserName());
      assertEquals("Alice", row.getNickName());
      Set<String> fields = fieldNames(PersonCandidateVO.class);
      assertEquals(Set.of("userId", "userName", "nickName"), fields);
      assertFalse(fields.contains("phonenumber"));
      assertFalse(fields.contains("email"));
      assertFalse(fields.contains("password"));
      assertFalse(fields.contains("roles"));
    }
  }

  @Test
  void searchRejectsOversizedKeyword() {
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(SecurityUtils::requireLoginUser).thenReturn(login());
      ServiceException ex =
          assertThrows(ServiceException.class, () -> app.search(query("x".repeat(65), 10)));
      assertTrue(ex.getMessage().contains("64"));
      verifyNoInteractions(users);
    }
  }

  @Test
  void searchCapsLimitAtFifty() {
    when(users.searchActiveByKeyword(null)).thenReturn(List.of());
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(SecurityUtils::requireLoginUser).thenReturn(login());
      app.search(query(null, 999));
      verify(users).searchActiveByKeyword(null);
      assertEquals(50, PersonPickerAppService.normalizeLimit(999));
      assertEquals(20, PersonPickerAppService.normalizeLimit(null));
    }
  }

  @Test
  void resolveDropsDisabledAccounts() {
    SysUser active = user(1L, "alice", "Alice", "0");
    SysUser disabled = user(2L, "bob", "Bob", "1");
    when(users.findByUserNamesForPicker(List.of("alice", "bob")))
        .thenReturn(List.of(active, disabled));
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(SecurityUtils::requireLoginUser).thenReturn(login());
      List<PersonCandidateVO> rows = app.resolve(List.of("alice", "bob"));
      assertEquals(1, rows.size());
      assertEquals("alice", rows.get(0).getUserName());
    }
  }

  @Test
  void resolveDoesNotGrantUserManagementPermissionCheck() {
    when(users.findByUserNamesForPicker(List.of("alice")))
        .thenReturn(List.of(user(1L, "alice", "A", "0")));
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(SecurityUtils::requireLoginUser).thenReturn(login());
      // hasPermi never consulted — business picker is login-scoped only
      app.resolve(List.of("alice"));
      security.verify(SecurityUtils::requireLoginUser);
      security.verifyNoMoreInteractions();
    }
  }

  private static PersonPickerQueryDTO query(String keyword, Integer limit) {
    PersonPickerQueryDTO dto = new PersonPickerQueryDTO();
    dto.setKeyword(keyword);
    dto.setLimit(limit);
    return dto;
  }

  private static SysUser user(Long id, String name, String nick, String status) {
    SysUser user = new SysUser();
    user.setUserId(id);
    user.setUserName(name);
    user.setNickName(nick);
    user.setStatus(status);
    user.setDelFlag("0");
    return user;
  }

  private static LoginUser login() {
    LoginUser user = new LoginUser();
    user.setUserId(9L);
    user.setPermissions(Set.of("demo:application:list"));
    return user;
  }

  private static Set<String> fieldNames(Class<?> type) {
    return java.util.Arrays.stream(type.getDeclaredFields())
        .map(Field::getName)
        .filter(name -> !name.startsWith("$") && !name.equals("serialVersionUID"))
        .collect(java.util.stream.Collectors.toSet());
  }
}
