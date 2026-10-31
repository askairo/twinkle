package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.exception.ServiceException;
import com.twinkle.example.appservice.*;
import com.twinkle.example.controller.ExampleController;
import com.twinkle.example.domain.dto.ExampleDTO;
import com.twinkle.example.domain.dto.ExampleQueryDTO;
import com.twinkle.system.appservice.FileStorageAppService;
import com.twinkle.web.controller.common.OSSController;
import com.twinkle.workbench.domain.assembler.PersonalTodoAssembler;
import com.twinkle.workbench.domain.vo.PersonalTodoGroupVO;
import com.twinkle.workbench.domain.vo.PersonalTodoResponse;
import com.twinkle.workbench.domain.vo.PersonalTodoSummaryVO;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/**
 * Real serializers and schema converters around mock business seams; no remote calls or Spring
 * context.
 */
class BusinessResponseContractTest {
  private final JsonMapper json = JsonMapper.builder().build();

  /** Overlapping actions must remain separate from the top-level distinct document total. */
  @Test
  void todoResponseKeepsVersion2WireAndActualTotal() {
    var group =
        new PersonalTodoGroupVO(
            "example",
            "业务功能示例",
            List.of(
                new PersonalTodoGroupVO.Action("approve", "待我审批", 1),
                new PersonalTodoGroupVO.Action("resubmit", "退回待修改", 1)));
    var tree =
        json.valueToTree(
            PersonalTodoAssembler.response(new PersonalTodoSummaryVO(List.of(group), 1)));
    assertEquals(4, tree.size());
    assertEquals(200, tree.get("code").asInt());
    assertEquals("成功", tree.get("msg").asString());
    assertTrue(tree.get("data").isArray());
    assertEquals(2, tree.get("data").get(0).get("actions").size());
    assertEquals(1L, tree.get("todoTotal").asLong());
    assertFalse(tree.get("data").isObject());
    var empty =
        json.valueToTree(PersonalTodoAssembler.response(new PersonalTodoSummaryVO(List.of(), 0)));
    assertTrue(empty.get("data").isArray());
    assertEquals(0, empty.get("data").size());
    assertEquals(0, empty.get("todoTotal").asInt());
  }

  /** A string supplier ID must stay in data rather than the message overload. */
  @Test
  void supplierCreationAndExportKeepExactStringIds() {
    var creations = mock(ExampleCreationAppService.class);
    var exports = mock(ExampleExportAppService.class);
    var controller =
        new ExampleController(
            mock(com.twinkle.example.appservice.ExampleQueryAppService.class),
            mock(ExampleAppService.class),
            mock(ExampleCommandAppService.class),
            creations,
            mock(ExampleApprovalAppService.class),
            exports);
    var dto = new ExampleDTO();
    when(creations.create(dto, true)).thenReturn("9007199254740993");
    when(exports.export(any())).thenReturn("9007199254740995");
    var create = json.valueToTree(controller.create(dto, true));
    assertTrue(create.get("data").isString());
    assertEquals("9007199254740993", create.get("data").asString());
    assertEquals("已提交审批", create.get("msg").asString());
    var export = json.valueToTree(controller.export(new ExampleQueryDTO()));
    assertEquals("9007199254740995", export.get("data").asString());
    assertEquals("导出任务已创建", export.get("msg").asString());
    verify(creations).create(dto, true);
    verify(exports).export(any());
  }

  /** Existing service rejections propagate instead of becoming successful empty responses. */
  @Test
  void businessFailureIsNotSwallowed() {
    var examples = mock(ExampleAppService.class);
    var controller =
        new ExampleController(
            mock(com.twinkle.example.appservice.ExampleQueryAppService.class),
            examples,
            mock(ExampleCommandAppService.class),
            mock(ExampleCreationAppService.class),
            mock(ExampleApprovalAppService.class),
            mock(ExampleExportAppService.class));
    var failure = new ServiceException("fixture-denied", 403);
    doThrow(failure).when(examples).delete(52L);
    assertSame(failure, assertThrows(ServiceException.class, () -> controller.delete(52L)));
  }

  /** File string paths and IDs remain data; the serializer test never fetches a real URL. */
  @Test
  void fileUrlUsesStringData() {
    var storage = mock(FileStorageAppService.class);
    when(storage.url("fixture-file")).thenReturn("https://files.example.invalid/synthetic");
    var response = new OSSController(storage).url("fixture-file");
    assertEquals("成功", response.getMsg());
    assertEquals(
        "https://files.example.invalid/synthetic",
        json.valueToTree(response).get("data").asString());
  }

  /** Endpoint generic signatures resolve into concrete schemas, not untyped Map payloads. */
  @Test
  void swaggerResolvesBusinessPayloadTypes() throws Exception {
    var converter = ModelConverters.getInstance();
    var supplierType =
        ExampleController.class.getMethod("detail", Long.class).getGenericReturnType();
    Schema<?> supplier = converter.resolveAsResolvedSchema(new AnnotatedType(supplierType)).schema;
    assertNotNull(supplier.getProperties().get("data").get$ref());
    assertTrue(supplier.getProperties().get("data").get$ref().endsWith("ExampleVO"));
    var exportType =
        ExampleController.class.getMethod("export", ExampleQueryDTO.class).getGenericReturnType();
    Schema<?> export = converter.resolveAsResolvedSchema(new AnnotatedType(exportType)).schema;
    assertEquals("string", export.getProperties().get("data").getType());
    Schema<?> todo = converter.readAll(PersonalTodoResponse.class).get("PersonalTodoResponse");
    assertEquals("array", todo.getProperties().get("data").getType());
    assertNotNull(todo.getProperties().get("data").getItems());
    assertEquals("integer", todo.getProperties().get("todoTotal").getType());
  }
}
