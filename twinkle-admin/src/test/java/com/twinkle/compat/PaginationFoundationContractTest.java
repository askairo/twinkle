package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.github.pagehelper.Page;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.BaseDTO;
import com.twinkle.common.core.domain.BaseEntity;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.utils.PageUtils;
import com.twinkle.web.controller.system.*;
import com.twinkle.web.controller.monitor.*;
import com.twinkle.quartz.controller.SysJobController;
import com.twinkle.quartz.controller.SysJobLogController;
import com.twinkle.generator.controller.GenController;
import com.twinkle.activiti.controller.WorkflowController;
import com.twinkle.common.controller.CommonAttachmentController;
import com.twinkle.common.controller.ReportTaskController;
import com.twinkle.demo.controller.ApplicationController;
import com.twinkle.supplier.controller.SupplierController;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import java.lang.reflect.ParameterizedType;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/** Pagination type/metadata contracts only: no new paging policy, data access or Spring application. */
class PaginationFoundationContractTest {
  private final JsonMapper json = JsonMapper.builder().build();

  /** Constructor accepts a 64-bit total without truncation; its original default code/msg remain. */
  @Test void constructorPreservesLargeTotalsAndDefaultWireShape() {
    long count = (long) Integer.MAX_VALUE + 42;
    var value = new TableDataInfo<>(List.of("fixture"), count);
    var tree = json.valueToTree(value);
    assertEquals(count, value.getTotal());
    assertEquals(count, tree.get("total").asLong());
    assertEquals(4, tree.size());
    assertEquals(0, tree.get("code").asInt());
    assertTrue(tree.get("msg").isNull());
    assertTrue(tree.get("rows").isArray());
    assertFalse(tree.has("data"));
  }

  /** BaseController retains the full PageHelper total rather than replacing it with current-page size. */
  @Test void pageMetadataSurvivesTheControllerEnvelope() {
    var rows = new Page<String>(2, 10);
    rows.setTotal(5001L); rows.add("fixture");
    var response = new Fixture().page(rows);
    assertEquals(5001L, response.getTotal());
    assertEquals(1, response.getRows().size());
    assertEquals(200, response.getCode());
    assertEquals("查询成功", response.getMsg());
  }

  /** Entity-to-view conversion still retains the Page metadata before wrapping. */
  @Test void convertedRowsKeepLongTotalsAndPageCoordinates() {
    var source = new Page<Long>(3, 10);
    long total = (long) Integer.MAX_VALUE + 7;
    source.setTotal(total); source.add(52L);
    var converted = PageUtils.toPage(source, List.of("fixture-view"));
    assertInstanceOf(Page.class, converted);
    assertEquals(3, ((Page<?>) converted).getPageNum());
    assertEquals(10, ((Page<?>) converted).getPageSize());
    assertEquals(total, new Fixture().page(converted).getTotal());
  }

  /** A successful empty list remains rows:[]/total:0 rather than null or a nested data object. */
  @Test void emptyPagePreservesItsJsonContract() {
    var tree = json.valueToTree(new Fixture().page(List.of()));
    assertEquals(4, tree.size());
    assertEquals(0, tree.get("total").asLong());
    assertEquals(200, tree.get("code").asInt());
    assertTrue(tree.get("rows").isArray());
    assertEquals(0, tree.get("rows").size());
    assertFalse(tree.has("data"));
  }

  /** Every formerly raw controller declaration identifies List<actual row> without altering bodies. */
  @Test void controllerPaginationTypesAreConcreteContainers() {
    int checked = 0;
    for (var type : List.of(SysConfigController.class, SysUserController.class, SysRoleController.class,
        SysDictDataController.class, SysDictTypeController.class, SysPostController.class, SysNoticeController.class,
        SysLogininforController.class, SysOperlogController.class, SysUserOnlineController.class,
        SysJobController.class, SysJobLogController.class, GenController.class, WorkflowController.class,
        CommonAttachmentController.class, ReportTaskController.class, ApplicationController.class, SupplierController.class)) {
      for (var method : type.getDeclaredMethods()) if (method.getReturnType() == TableDataInfo.class) {
        checked++;
        var envelope = assertInstanceOf(ParameterizedType.class, method.getGenericReturnType(), method.toString());
        var rows = assertInstanceOf(ParameterizedType.class, envelope.getActualTypeArguments()[0], method.toString());
        assertEquals(List.class, rows.getRawType());
        assertNotEquals(Object.class, rows.getActualTypeArguments()[0]);
      }
    }
    assertTrue(checked >= 24);
  }

  /** Swagger sees an actual rows array/model and a 64-bit total, not an untyped response. */
  @Test void swaggerResolvesArrayItemsAndInt64Total() throws Exception {
    var type = SysUserController.class.getMethod("list", SysUser.class).getGenericReturnType();
    Schema<?> schema = ModelConverters.getInstance().resolveAsResolvedSchema(new AnnotatedType(type)).schema;
    assertEquals("array", schema.getProperties().get("rows").getType());
    assertTrue(schema.getProperties().get("rows").getItems().get$ref().endsWith("SysUser"));
    assertEquals("integer", schema.getProperties().get("total").getType());
    assertEquals("int64", schema.getProperties().get("total").getFormat());
    assertNull(schema.getProperties().get("data"));
  }

  /** No generic base method can silently stamp a business operation as the administrator anymore. */
  @Test void unusedAdministratorDefaultsAreRetiredWithoutChangingAuditSetters() {
    assertThrows(NoSuchMethodException.class, () -> BaseEntity.class.getMethod("setDefaultValues"));
    assertThrows(NoSuchMethodException.class, () -> BaseDTO.class.getMethod("setCreatorInfoWithAdmin"));
    assertThrows(NoSuchMethodException.class, () -> BaseDTO.class.getMethod("setUpdateInfoWithAdmin"));
    var entity = new BaseEntity(); var dto = new BaseDTO();
    assertNull(entity.getCreateId()); assertNull(dto.getCreateId());
    entity.setCreateId(52L); dto.setUpdateId(53L);
    assertEquals(52L, entity.getCreateId()); assertEquals(53L, dto.getUpdateId());
  }

  /** Generated list/tab signatures follow the existing whole-container generic convention. */
  @Test void workflowTemplatesUseListContainersForRows() throws Exception {
    for (String name : List.of("applyController.java.vm", "processController.java.vm")) {
      try (var input = getClass().getClassLoader().getResourceAsStream("vm/java/controller/" + name)) {
        assertNotNull(input);
        String source = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(source.contains("TableDataInfo<List<${ClassName}VO>> list"));
        assertTrue(source.contains("TableDataInfo<List<TabVO>> getTabs"));
      }
    }
  }

  /** Expose only the original paging-envelope helper for this pure fixture. */
  private static class Fixture extends BaseController {
    /** @param rows precomputed current page @param <T> actual row type @return original envelope */
    <T> TableDataInfo<List<T>> page(List<T> rows) { return getDataTable(rows); }
  }
}
