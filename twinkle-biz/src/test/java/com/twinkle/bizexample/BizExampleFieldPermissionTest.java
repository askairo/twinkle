package com.twinkle.bizexample;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.bizexample.appservice.BizExampleAttachmentAppService;
import com.twinkle.bizexample.appservice.BizExampleFieldPermissionGate;
import com.twinkle.bizexample.domain.vo.BizExampleExportRow;
import com.twinkle.bizexample.domain.vo.BizExampleVO;
import com.twinkle.common.annotation.field.EnableFieldPermission;
import com.twinkle.common.annotation.field.FieldPermission;
import com.twinkle.common.annotation.field.JsonFieldPermission;
import com.twinkle.common.config.serializer.FieldPermissionJsonSerializer;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.utils.ConfigUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.field.FieldMaskProcessor;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import tools.jackson.databind.json.JsonMapper;

/** bizExample 字段权限双路径：序列化 API + 注解导出；不重做 DataScope / FeatureScope。 */
class BizExampleFieldPermissionTest {

  private BizExampleVO sample(String applicantId) {
    return new BizExampleVO(
        "1",
        "BE-01",
        "Fixture Co",
        "Fix",
        "91310000MA1K3EXAMPLE",
        "Shanghai Fixture Rd",
        "approved",
        applicantId,
        "Fixture Owner",
        "note",
        0L,
        new Date(0),
        new Date(0),
        List.of(),
        List.of());
  }

  @Test
  void attachmentTypeNeutralized() {
    assertEquals("biz_example_qualification", BizExampleAttachmentAppService.TYPE);
    assertFalse(BizExampleAttachmentAppService.TYPE.contains("supplier"));
  }

  @Test
  void serializePathMasksWithoutColumnPermission() {
    SysUser user = new SysUser();
    user.setUserId(9L);
    user.setUserName("field-demo");
    user.setNickName("field-demo");
    user.setColumnPermissions(Set.of());
    LoginUser login = new LoginUser();
    login.setUserId(9L);
    login.setUser(user);
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class);
        MockedStatic<ConfigUtils> config = mockStatic(ConfigUtils.class)) {
      security.when(SecurityUtils::getLoginUser).thenReturn(login);
      security.when(SecurityUtils::isAdmin).thenReturn(false);
      security.when(SecurityUtils::getColumnPermissions).thenReturn(Set.of());
      config.when(() -> ConfigUtils.getConfigCache(CacheConstants.MASK)).thenReturn("***");
      JsonMapper mapper = JsonMapper.builder().build();
      String denied = mapper.writeValueAsString(sample("99"));
      assertTrue(denied.contains("***"));
      assertFalse(denied.contains("91310000MA1K3EXAMPLE"));
      assertFalse(denied.contains("Shanghai Fixture Rd"));
      security
          .when(SecurityUtils::getColumnPermissions)
          .thenReturn(Set.of("bizExample:creditCode", "bizExample:address"));
      String allowed = mapper.writeValueAsString(sample("99"));
      assertTrue(allowed.contains("91310000MA1K3EXAMPLE"));
      assertTrue(allowed.contains("Shanghai Fixture Rd"));
    }
  }

  @Test
  void serializePathOwnerBypassesMask() {
    SysUser user = new SysUser();
    user.setUserId(9L);
    user.setUserName("owner");
    user.setNickName("owner");
    user.setColumnPermissions(Set.of());
    LoginUser login = new LoginUser();
    login.setUserId(9L);
    login.setUser(user);
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class);
        MockedStatic<ConfigUtils> config = mockStatic(ConfigUtils.class)) {
      security.when(SecurityUtils::getLoginUser).thenReturn(login);
      security.when(SecurityUtils::isAdmin).thenReturn(false);
      security.when(SecurityUtils::getColumnPermissions).thenReturn(Set.of());
      config.when(() -> ConfigUtils.getConfigCache(CacheConstants.MASK)).thenReturn("***");
      String json = JsonMapper.builder().build().writeValueAsString(sample("9"));
      assertTrue(json.contains("91310000MA1K3EXAMPLE"));
      assertTrue(json.contains("Shanghai Fixture Rd"));
    }
  }

  @Test
  void annotatePathMasksExportRows() {
    BizExampleExportRow row = new BizExampleExportRow();
    row.setCreditCode("91310000MA1K3EXAMPLE");
    row.setAddress("Shanghai Fixture Rd");
    row.setApplicantId("99");
    FieldMaskProcessor.maskFields(List.of(row), Set.of(), "***");
    assertEquals("***", row.getCreditCode());
    assertEquals("***", row.getAddress());
    row.setCreditCode("91310000MA1K3EXAMPLE");
    row.setAddress("Shanghai Fixture Rd");
    FieldMaskProcessor.maskFields(
        List.of(row), Set.of("bizExample:creditCode", "bizExample:address"), "***");
    assertEquals("91310000MA1K3EXAMPLE", row.getCreditCode());
    assertEquals("Shanghai Fixture Rd", row.getAddress());
  }

  @Test
  void annotatePathPartialPermissionKeepsOthersMasked() {
    BizExampleExportRow row = new BizExampleExportRow();
    row.setCreditCode("91310000MA1K3EXAMPLE");
    row.setAddress("Shanghai Fixture Rd");
    FieldMaskProcessor.maskFields(List.of(row), Set.of("bizExample:address"), "***");
    assertEquals("***", row.getCreditCode());
    assertEquals("Shanghai Fixture Rd", row.getAddress());
  }

  @Test
  void voAndExportCarryDualPathAnnotations() throws Exception {
    assertEquals(
        "bizExample:creditCode",
        BizExampleVO.class
            .getDeclaredField("creditCode")
            .getAnnotation(JsonFieldPermission.class)
            .value());
    assertEquals(
        "bizExample:address",
        BizExampleVO.class
            .getDeclaredField("address")
            .getAnnotation(JsonFieldPermission.class)
            .value());
    assertEquals(
        "bizExample:creditCode",
        BizExampleVO.class
            .getRecordComponents()[4]
            .getAnnotation(JsonFieldPermission.class)
            .value());
    assertEquals(
        "bizExample:address",
        BizExampleVO.class
            .getRecordComponents()[5]
            .getAnnotation(JsonFieldPermission.class)
            .value());
    assertEquals(
        FieldPermissionJsonSerializer.class,
        JsonFieldPermission.class
            .getAnnotation(tools.jackson.databind.annotation.JsonSerialize.class)
            .using());
    assertEquals(
        "bizExample:creditCode",
        BizExampleExportRow.class
            .getDeclaredField("creditCode")
            .getAnnotation(FieldPermission.class)
            .value());
    assertEquals(
        "bizExample:address",
        BizExampleExportRow.class
            .getDeclaredField("address")
            .getAnnotation(FieldPermission.class)
            .value());
    Method gate = BizExampleFieldPermissionGate.class.getMethod("maskExportRows", List.class);
    assertNotNull(gate.getAnnotation(EnableFieldPermission.class));
  }

  @Test
  void serializePathMasksBizExampleVoRecordWhenDenied() {
    SysUser user = new SysUser();
    user.setUserId(2L);
    user.setUserName("fp-user");
    user.setNickName("fp-user");
    LoginUser login = new LoginUser();
    login.setUserId(2L);
    login.setUser(user);
    BizExampleVO vo =
        new BizExampleVO(
            "1",
            "BE001",
            "Name",
            "SN",
            "CREDIT-SECRET",
            "ADDR-SECRET",
            "DRAFT",
            "99",
            "Other",
            null,
            1L,
            new Date(),
            new Date(),
            List.of(),
            List.of());
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class);
        MockedStatic<ConfigUtils> config = mockStatic(ConfigUtils.class)) {
      security.when(SecurityUtils::getLoginUser).thenReturn(login);
      security.when(SecurityUtils::isAdmin).thenReturn(false);
      security.when(SecurityUtils::getColumnPermissions).thenReturn(Set.of());
      config.when(() -> ConfigUtils.getConfigCache(CacheConstants.MASK)).thenReturn("***");
      JsonMapper mapper = JsonMapper.builder().build();
      String denied = mapper.writeValueAsString(vo);
      assertFalse(denied.contains("CREDIT-SECRET"));
      assertFalse(denied.contains("ADDR-SECRET"));
      assertTrue(denied.contains("***"));
      security
          .when(SecurityUtils::getColumnPermissions)
          .thenReturn(Set.of("bizExample:creditCode", "bizExample:address"));
      String allowed = mapper.writeValueAsString(vo);
      assertTrue(allowed.contains("CREDIT-SECRET"));
      assertTrue(allowed.contains("ADDR-SECRET"));
    }
  }
}
