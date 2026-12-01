package com.twinkle.common.core.domain.entity;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.common.constant.UserConstants;
import com.twinkle.common.utils.SecurityUtils;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/** 密码不应出现在接口、日志或固定短长度限制中。 */
class SysUserSecurityTest {
  /** 用户仍可提交新密码，但序列化永远不回传当前或历史密码。 */
  @Test
  void acceptsPasswordInputWithoutSerializingCredentials() throws Exception {
    JsonMapper mapper = JsonMapper.builder().build();
    SysUser user =
        mapper.readValue(
            "{\"userName\":\"sample\",\"password\":\"synthetic-test-value\",\"historyPwd\":\"synthetic-history\"}",
            SysUser.class);
    assertEquals("synthetic-test-value", user.getPassword());
    String json = mapper.writeValueAsString(user);
    assertFalse(json.contains("password"));
    assertFalse(json.contains("historyPwd"));
    assertFalse(user.toString().contains("synthetic-test-value"));
  }

  /** 创建接口允许的账号长度必须同样可以进入登录校验。 */
  @Test
  void usernameCreationAndLoginLimitsAgree() throws Exception {
    var size =
        SysUser.class
            .getMethod("getUserName")
            .getAnnotation(jakarta.validation.constraints.Size.class);
    assertNotNull(size);
    assertEquals(size.max(), UserConstants.USERNAME_MAX_LENGTH);
    assertTrue("supplier_fixture_account".length() <= UserConstants.USERNAME_MAX_LENGTH);
  }

  /** 初始化生成的长随机密码符合登录限制，并可正确 BCrypt 校验。 */
  @Test
  void supportsGeneratedLongPasswords() {
    String synthetic = "0123456789abcdef0123456789abcdef012345";
    assertTrue(synthetic.length() <= UserConstants.PASSWORD_MAX_LENGTH);
    assertTrue(SecurityUtils.matchesPassword(synthetic, SecurityUtils.encryptPassword(synthetic)));
  }
}
