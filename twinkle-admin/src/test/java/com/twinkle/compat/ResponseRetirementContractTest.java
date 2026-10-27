package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.file.FileUploadUtils;
import com.twinkle.generator.controller.GenController;
import com.twinkle.generator.domain.GenTable;
import com.twinkle.generator.domain.assembler.GenResponseAssembler;
import com.twinkle.generator.service.IGenTableService;
import com.twinkle.web.controller.common.CommonController;
import com.twinkle.web.domain.assembler.CacheInfoAssembler;
import com.twinkle.web.domain.assembler.LocalUploadAssembler;
import com.twinkle.web.domain.vo.CacheInfoVO;
import com.twinkle.web.domain.vo.LocalUploadResponse;
import com.twinkle.web.domain.vo.LocalUploadsResponse;
import com.twinkle.framework.web.exception.GlobalExceptionHandler;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

/** Retirement and the remaining special payloads; no actual uploads, Redis, SQL or code generation. */
class ResponseRetirementContractTest {
  private final JsonMapper json = JsonMapper.builder().build();

  /** Removed implementations must not survive through old source or stale isolated class files. */
  @Test void legacyClassesAndDuplicateHelperAreAbsent() {
    for (String name : List.of("com.twinkle.common.core.domain.AjaxResult", "com.twinkle.common.core.domain.R"))
      assertThrows(ClassNotFoundException.class, () -> Class.forName(name, false, getClass().getClassLoader()));
    assertThrows(NoSuchMethodException.class, () -> BaseController.class.getDeclaredMethod("toAjaxNew", int.class));
    assertThrows(NoSuchMethodException.class, () -> BaseController.class.getDeclaredMethod("toAjaxNew", boolean.class));
    assertThrows(NoSuchMethodException.class, () -> AjaxResultNew.class.getDeclaredMethod("success", String.class));
  }

  /** Integer and boolean helper paths both preserve the old success/failure boundary without data. */
  @Test void consolidatedHelperReturnsVoidForBothResultKinds() {
    var controller = new HelperFixture();
    for (int rows : new int[] {-1, 0, 1}) {
      var value = controller.rows(rows);
      assertEquals(rows > 0 ? 200 : 500, value.getCode());
      assertFalse(json.valueToTree(value).has("data"));
    }
    assertEquals(500, controller.result(false).getCode());
    assertEquals(200, controller.result(true).getCode());
  }

  /** Null original filenames were historically present, not omitted, in successful upload bodies. */
  @Test void localUploadPreservesTopLevelFieldsIncludingNullOriginal() {
    var tree = json.valueToTree(LocalUploadAssembler.single("https://example.invalid/fixture", "/fixture/upload.txt", null));
    assertEquals(6, tree.size());
    assertEquals("https://example.invalid/fixture", tree.get("url").asString());
    assertEquals("/fixture/upload.txt", tree.get("fileName").asString());
    assertEquals("upload.txt", tree.get("newFileName").asString());
    assertTrue(tree.get("originalFilename").isNull());
    assertFalse(tree.has("data"));
  }

  /** Multiple upload strings are not silently converted into arrays during response cleanup. */
  @Test void multipleUploadsKeepCommaJoinedStrings() {
    var tree = json.valueToTree(LocalUploadAssembler.multiple(List.of("one", "two"), List.of("a", "b"), List.of("c", "d"), List.of("e", "f")));
    assertEquals(6, tree.size());
    assertEquals("one,two", tree.get("urls").asString());
    assertEquals("a,b", tree.get("fileNames").asString());
    assertEquals("c,d", tree.get("newFileNames").asString());
    assertEquals("e,f", tree.get("originalFilenames").asString());
  }

  /** Unified advice emits the same code/message when upload fails; the static upload never writes. */
  @Test void uploadFailuresKeepTheirOldEnvelopeThroughAdvice() throws Exception {
    var file = new MockMultipartFile("file", "fixture.txt", "text/plain", new byte[] {1});
    try (var uploads = mockStatic(FileUploadUtils.class)) {
      uploads.when(() -> FileUploadUtils.upload(anyString(), eq(file))).thenThrow(new IOException("fixture-upload-failed"));
      var failure = assertThrows(ServiceException.class, () -> new CommonController().uploadFile(file));
      var body = new GlobalExceptionHandler().handleServiceException(failure, new MockHttpServletRequest());
      var tree = json.valueToTree(body);
      assertEquals(2, tree.size());
      assertEquals(500, tree.get("code").asInt());
      assertEquals("fixture-upload-failed", tree.get("msg").asString());
      assertFalse(tree.has("url"));
    }
  }

  /** Redis strings remain strings, including call counts and an unknown count's null value. */
  @Test void cacheMetricsKeepTheirFixedShapeAndStringValues() {
    var info = new Properties(); info.setProperty("fixture_metric", "001");
    var commands = new Properties(); commands.setProperty("cmdstat_fixture", "calls=007,usec=1");
    var tree = json.valueToTree(CacheInfoAssembler.view(info, commands, 4L));
    assertEquals(3, tree.size());
    assertEquals("001", tree.get("info").get("fixture_metric").asString());
    assertEquals(4, tree.get("dbSize").asInt());
    assertEquals("fixture", tree.get("commandStats").get(0).get("name").asString());
    assertEquals("007", tree.get("commandStats").get(0).get("value").asString());
    commands.setProperty("cmdstat_fixture", "unknown-format");
    assertTrue(json.valueToTree(CacheInfoAssembler.view(info, commands, null)).get("commandStats").get(0).get("value").isNull());
  }

  /** Generator detail fields stay inside data rather than becoming arbitrary response extensions. */
  @Test void generatorConfigurationHasExplicitInfoRowsAndTables() {
    var table = new GenTable(); table.setTableName("fixture_table");
    var value = AjaxResultNew.success(GenResponseAssembler.info(table, List.of(), List.of()));
    var tree = json.valueToTree(value);
    assertEquals("fixture_table", tree.get("data").get("info").get("tableName").asString());
    assertTrue(tree.get("data").get("rows").isArray());
    assertTrue(tree.get("data").get("tables").isArray());
    assertFalse(tree.has("info"));
  }

  /** Preview really is a template-path-to-text dictionary, not Map<String,Object> metadata. */
  @Test void generatorPreviewKeepsItsDynamicStringMap() throws Exception {
    var service = mock(IGenTableService.class);
    var controller = new GenController();
    ReflectionTestUtils.setField(controller, "genTableService", service);
    when(service.previewCode(42L)).thenReturn(Map.of("java/Fixture.java", "fixture source"));
    assertEquals("fixture source", json.valueToTree(controller.preview(42L)).get("data").get("java/Fixture.java").asString());
    Schema<?> schema = ModelConverters.getInstance().resolveAsResolvedSchema(new AnnotatedType(
        GenController.class.getMethod("preview", Long.class).getGenericReturnType())).schema;
    var values = (Schema<?>) schema.getProperties().get("data").getAdditionalProperties();
    assertEquals("string", values.getType());
  }

  /** Named success payloads expose their actual fields, including dynamic metrics only at its proper leaf. */
  @Test void uploadAndCacheSchemasAreExplicit() {
    Schema<?> single = ModelConverters.getInstance().readAll(LocalUploadResponse.class).get("LocalUploadResponse");
    for (String field : List.of("url", "fileName", "newFileName", "originalFilename"))
      assertEquals("string", single.getProperties().get(field).getType());
    Schema<?> multiple = ModelConverters.getInstance().readAll(LocalUploadsResponse.class).get("LocalUploadsResponse");
    assertEquals("string", multiple.getProperties().get("urls").getType());
    Schema<?> cache = ModelConverters.getInstance().readAll(CacheInfoVO.class).get("CacheInfoVO");
    assertEquals("array", cache.getProperties().get("commandStats").getType());
    assertEquals("string", ((Schema<?>) cache.getProperties().get("info").getAdditionalProperties()).getType());
  }

  /** Only exposes protected helper seams to this pure unit fixture. */
  private static class HelperFixture extends BaseController {
    /** @param rows synthetic affected rows @return helper response */
    AjaxResultNew<Void> rows(int rows) { return toAjax(rows); }
    /** @param result synthetic operation result @return helper response */
    AjaxResultNew<Void> result(boolean result) { return toAjax(result); }
  }
}
