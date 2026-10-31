package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.core.type.TypeReference;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.web.domain.vo.LoginResponse;
import com.twinkle.workbench.domain.vo.PersonalTodoResponse;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import java.io.ObjectStreamClass;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/**
 * Renamed Java identities retain the existing wire, container and factory contracts; no services.
 */
class ResponseWrapperNamingContractTest {
  private final JsonMapper json = JsonMapper.builder().build();

  /**
   * New names keep package placement, independent envelopes and explicit special-response
   * subclasses.
   */
  @Test
  void renamedClassesKeepTheirRolesAndSerialVersion() {
    assertEquals("com.twinkle.common.core.domain.ApiResult", ApiResult.class.getName());
    assertEquals("com.twinkle.common.core.page.PageResult", PageResult.class.getName());
    assertFalse(Map.class.isAssignableFrom(ApiResult.class));
    assertFalse(ApiResult.class.isAssignableFrom(PageResult.class));
    assertEquals(ApiResult.class, LoginResponse.class.getSuperclass());
    assertEquals(ApiResult.class, PersonalTodoResponse.class.getSuperclass());
    assertEquals(1L, ObjectStreamClass.lookup(ApiResult.class).getSerialVersionUID());
    assertEquals(1L, ObjectStreamClass.lookup(PageResult.class).getSerialVersionUID());
  }

  /** Default JSON serializers do not expose Java type names or move ordinary data into rows. */
  @Test
  void jacksonAndFastjsonRetainTheDataEnvelope() throws Exception {
    var value = ApiResult.success("fixture-data");
    for (String encoded : List.of(json.writeValueAsString(value), JSON.toJSONString(value))) {
      var tree = json.readTree(encoded);
      assertEquals(Set.of("code", "msg", "data"), tree.propertyNames());
      assertEquals(200, tree.get("code").asInt());
      assertEquals("操作成功", tree.get("msg").asString());
      assertEquals("fixture-data", tree.get("data").asString());
    }
  }

  /**
   * Paging still wraps a complete List container, preserves long totals and emits no data property.
   */
  @Test
  void jacksonAndFastjsonRetainThePageEnvelope() throws Exception {
    PageResult<List<String>> value =
        new PageResult<>(List.of("fixture-row"), (long) Integer.MAX_VALUE + 9);
    value.setCode(200);
    value.setMsg("查询成功");
    for (String encoded : List.of(json.writeValueAsString(value), JSON.toJSONString(value))) {
      var tree = json.readTree(encoded);
      assertEquals(Set.of("code", "msg", "rows", "total"), tree.propertyNames());
      assertEquals("fixture-row", tree.get("rows").get(0).asString());
      assertEquals((long) Integer.MAX_VALUE + 9, tree.get("total").asLong());
      assertEquals(200, tree.get("code").asInt());
    }
    assertEquals(
        PageResult.class.getTypeParameters()[0],
        PageResult.class.getDeclaredField("rows").getGenericType());
    assertEquals(long.class, PageResult.class.getDeclaredField("total").getType());
  }

  /**
   * Null payload omission, explicit message arity, warning data and failure codes remain
   * independent.
   */
  @Test
  void emptyAndFailureFactoriesHaveNoNewPayloads() throws Exception {
    for (var value :
        List.of(
            ApiResult.<Void>success(),
            ApiResult.<Void>success("fixture-message", null),
            ApiResult.<Void>error(403, "fixture-denied"),
            ApiResult.fromRows(0))) {
      for (String encoded : List.of(json.writeValueAsString(value), JSON.toJSONString(value))) {
        var tree = json.readTree(encoded);
        assertEquals(Set.of("code", "msg"), tree.propertyNames());
      }
    }
    var warning = ApiResult.warn("fixture-warning", List.of("fixture"));
    assertEquals(601, warning.getCode());
    assertEquals(List.of("fixture"), warning.getData());
    assertEquals("fixture-message", ApiResult.success("fixture-message", null).getMsg());
  }

  /**
   * Swagger component identities follow the new Java names without changing payload field types.
   */
  @Test
  void swaggerResolvesBothRenamedGenericContracts() {
    var converters = ModelConverters.getInstance();
    Schema<?> data =
        converters.resolveAsResolvedSchema(
                new AnnotatedType(new TypeReference<ApiResult<String>>() {}.getType()))
            .schema;
    Schema<?> page =
        converters.resolveAsResolvedSchema(
                new AnnotatedType(new TypeReference<PageResult<List<SysUser>>>() {}.getType()))
            .schema;
    assertTrue(data.getName().startsWith("ApiResult"));
    assertEquals("string", data.getProperties().get("data").getType());
    assertTrue(page.getName().startsWith("PageResult"));
    assertEquals("array", page.getProperties().get("rows").getType());
    assertTrue(page.getProperties().get("rows").getItems().get$ref().endsWith("SysUser"));
    assertEquals("int64", page.getProperties().get("total").getFormat());
    assertFalse(page.getProperties().containsKey("data"));
    assertEquals(1, PageResult.class.getTypeParameters().length);
    assertInstanceOf(
        ParameterizedType.class, new TypeReference<PageResult<List<SysUser>>>() {}.getType());
  }
}
