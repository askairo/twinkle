package com.twinkle.common.config.serializer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.annotation.Sensitive;
import com.twinkle.common.annotation.field.JsonFieldPermission;
import com.twinkle.common.annotation.field.OwnerUser;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.enums.DesensitizedType;
import com.twinkle.common.utils.ConfigUtils;
import com.twinkle.common.utils.SecurityUtils;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import tools.jackson.databind.json.JsonMapper;

/**
 * Exercises actual migrated Twinkle annotation/serializer classes, not a substitute fixture
 * serializer.
 */
class Jackson3PermissionTest {
  static class Contact {
    @Sensitive(desensitizedType = DesensitizedType.PHONE)
    public String phone = "13800138000";

    @Sensitive(desensitizedType = DesensitizedType.EMAIL)
    public String email = "sample@example.invalid";
  }

  static class ProtectedAmount {
    @OwnerUser public Long owner = 3L;

    @JsonFieldPermission("spike:amount")
    public String amount = "fixture-amount";
  }

  /**
   * Missing authentication must mask and contextual serializers must not share another field's
   * strategy.
   */
  @Test
  void masksWithoutAuthenticationAndPreservesEachFieldStrategy() {
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security
          .when(SecurityUtils::getLoginUser)
          .thenThrow(new IllegalStateException("fixture unauthenticated"));
      JsonMapper mapper = JsonMapper.builder().build();
      String json = mapper.writeValueAsString(new Contact());
      assertTrue(json.contains("138****8000"));
      assertTrue(json.contains("s****@example.invalid"));
      assertFalse(json.contains("13800138000"));
      assertFalse(json.contains("sample@example.invalid"));
      assertEquals(json, mapper.writeValueAsString(new Contact()));
    }
  }

  /**
   * Denied fields stay masked; explicit permission, ownership and admin are evaluated on every
   * write.
   */
  @Test
  void preservesFieldPermissionOwnerAndAdministratorBoundaries() {
    SysUser user = new SysUser();
    user.setUserId(2L);
    user.setUserName("spike-user");
    user.setNickName("spike-user");
    LoginUser login = new LoginUser();
    login.setUserId(2L);
    login.setUser(user);
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class);
        MockedStatic<ConfigUtils> config = mockStatic(ConfigUtils.class)) {
      security.when(SecurityUtils::getLoginUser).thenReturn(login);
      security.when(SecurityUtils::isAdmin).thenReturn(false);
      security.when(SecurityUtils::getColumnPermissions).thenReturn(Set.of());
      config.when(() -> ConfigUtils.getConfigCache(CacheConstants.MASK)).thenReturn("***");
      JsonMapper mapper = JsonMapper.builder().build();
      ProtectedAmount fixture = new ProtectedAmount();
      assertFalse(mapper.writeValueAsString(fixture).contains("fixture-amount"));
      security.when(SecurityUtils::getColumnPermissions).thenReturn(Set.of("spike:amount"));
      assertTrue(mapper.writeValueAsString(fixture).contains("fixture-amount"));
      security.when(SecurityUtils::getColumnPermissions).thenReturn(Set.of());
      fixture.owner = 2L;
      assertTrue(mapper.writeValueAsString(fixture).contains("fixture-amount"));
      fixture.owner = 3L;
      assertFalse(mapper.writeValueAsString(fixture).contains("fixture-amount"));
      security.when(SecurityUtils::isAdmin).thenReturn(true);
      assertTrue(mapper.writeValueAsString(fixture).contains("fixture-amount"));
    }
  }
}
