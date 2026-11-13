package com.twinkle.common.utils.easyexcel;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.twinkle.common.annotation.DictKey;
import com.twinkle.common.annotation.ReadConverterExp;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.utils.DictUtils;
import com.twinkle.common.utils.easyexcel.converter.DictConverter;
import com.twinkle.common.utils.easyexcel.converter.IntegerDictConverter;
import com.twinkle.common.utils.easyexcel.converter.IntegerReadConverterExpConverter;
import com.twinkle.common.utils.easyexcel.converter.ReadConverterExpConverter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * Real in-memory XLSX bytes, not mocked spreadsheet conversions or external files/services.
 *
 * <p>Lives under {@code twinkle-admin} so full EasyExcel wiring (product {@code
 * twinkle-common}/{@code EasyExcelUtil} plus admin test classpath) is available without a common →
 * starter dependency. Lean platform aggregate does not own these Excel types.
 */
class ExcelMigrationContractTest {
  @Data
  @ExcelIgnoreUnannotated
  public static class Fixture {
    @ExcelProperty(value = "状态", converter = ReadConverterExpConverter.class)
    @ReadConverterExp("0=正常,1=停用")
    private String status;

    @ExcelProperty(value = "数字状态", converter = IntegerReadConverterExpConverter.class)
    @ReadConverterExp("0=正常,1=停用")
    private Integer numberStatus;

    @ExcelProperty(value = "多选", converter = ReadConverterExpConverter.class)
    @ReadConverterExp(value = "0=正常,1=停用", separator = ";")
    private String multiple;

    @ExcelProperty(value = "未知编码", converter = ReadConverterExpConverter.class)
    @ReadConverterExp("0=正常,1=停用")
    private String unknown;

    @ExcelProperty("日期")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date date;

    private String privateNote;
  }

  /**
   * User templates must expose only explicit Excel columns, not password/history/role internals.
   */
  @Test
  void userTemplateContainsOnlyExplicitColumns() throws Exception {
    var response = new MockHttpServletResponse();
    EasyExcelUtil.exportTemplate(response, "用户", SysUser.class);
    List<Map<Integer, String>> rows =
        EasyExcel.read(new ByteArrayInputStream(response.getContentAsByteArray()))
            .headRowNumber(0)
            .sheet()
            .doReadSync();
    var headers = new HashSet<>(rows.getFirst().values());
    var expected = new HashSet<String>();
    for (Class<?> type = SysUser.class; type != Object.class; type = type.getSuperclass())
      for (Field field : type.getDeclaredFields()) {
        var property = field.getAnnotation(ExcelProperty.class);
        if (property != null) expected.add(property.value()[0]);
      }
    assertEquals(expected, headers);
    assertFalse(headers.contains("password"));
    assertFalse(headers.contains("historyPwd"));
    assertTrue(response.getHeader("Content-Disposition").contains(".xlsx"));
  }

  /** Verify actual labels, numeric codes, multi-values and second-precision dates round trip. */
  @Test
  void workbookRoundTripsLabelsAndDates() throws Exception {
    var row = new Fixture();
    row.setStatus("0");
    row.setNumberStatus(1);
    row.setMultiple("0;1");
    row.setUnknown("unmapped");
    row.setPrivateNote("synthetic-private-marker");
    row.setDate(new Date(1792972800000L));
    byte[] bytes = EasyExcelUtil.exportToStream("fixture", List.of(row), Fixture.class);
    List<Map<Integer, String>> cells =
        EasyExcel.read(new ByteArrayInputStream(bytes)).headRowNumber(0).sheet().doReadSync();
    assertTrue(cells.get(1).containsValue("正常"));
    assertTrue(cells.get(1).containsValue("停用"));
    assertTrue(cells.get(1).containsValue("正常;停用"));
    assertFalse(cells.toString().contains("synthetic-private-marker"));
    List<Fixture> read =
        EasyExcel.read(new ByteArrayInputStream(bytes), Fixture.class, null).sheet().doReadSync();
    assertEquals(1, read.size());
    assertEquals("0", read.getFirst().getStatus());
    assertEquals(1, read.getFirst().getNumberStatus());
    assertEquals("0;1", read.getFirst().getMultiple());
    assertEquals("unmapped", read.getFirst().getUnknown());
    assertEquals(row.getDate(), read.getFirst().getDate());
  }

  /** Excel users may enter a numeric cell rather than a string label; do not turn it into null. */
  @Test
  void numericCellsImportAsCodes() {
    var buffer = new ByteArrayOutputStream();
    EasyExcel.write(buffer)
        .head(List.of(List.of("数字状态"), List.of("状态")))
        .sheet()
        .doWrite(List.of(List.of(1, 0)));
    List<Fixture> rows =
        EasyExcel.read(new ByteArrayInputStream(buffer.toByteArray()), Fixture.class, null)
            .sheet()
            .doReadSync();
    assertEquals(1, rows.getFirst().getNumberStatus());
    assertEquals("0", rows.getFirst().getStatus());
  }

  /** Unknown non-numeric integer labels must fail, not silently become null/normal status. */
  @Test
  void invalidIntegerIsRejected() {
    var converter = new IntegerReadConverterExpConverter();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            converter.convertToJavaData(
                new ReadCellData<Object>("not-an-integer"), null, new GlobalConfiguration()));
  }

  /** Empty segments and unknown values retain their position; separators are literal, not regex. */
  @Test
  void conversionHandlesEmptyAndUnknownSegments() {
    assertEquals("正常;停用", ReadConverterExpUtils.convertByExp("0;1", "0=正常,1=停用", ";"));
    assertEquals("0;1", ReadConverterExpUtils.reverseByExp("正常;停用", "0=正常,1=停用", ";"));
    assertEquals(";;", ReadConverterExpUtils.convertByExp(";;", "0=正常,1=停用", ";"));
    assertEquals("正常||停用|", ReadConverterExpUtils.convertByExp("0||1|", "0=正常,1=停用", "|"));
    assertEquals("0||1|", ReadConverterExpUtils.reverseByExp("正常||停用|", "0=正常,1=停用", "|"));
    assertEquals("unknown", ReadConverterExpUtils.reverseByExp("unknown", "0=正常", ","));
    assertNull(ReadConverterExpUtils.convertByExp(null, "0=正常", ","));
  }

  /** Caller-owned output streams remain open even after the XLSX writer is finalized. */
  @Test
  void outputStreamOwnershipIsPreserved() throws Exception {
    var stream = new CountingOutput();
    EasyExcelUtil.exportToStream(stream, "fixture", List.<Fixture>of(), Fixture.class);
    assertEquals(0, stream.closed);
    assertTrue(stream.size() > 0);
  }

  /** Both default and named-sheet imports close their owned upload stream exactly once. */
  @Test
  void uploadStreamIsClosedOnceForBothImports() throws Exception {
    var row = new Fixture();
    row.setStatus("0");
    byte[] bytes = EasyExcelUtil.exportToStream("fixture", List.of(row), Fixture.class);
    for (boolean named : List.of(false, true)) {
      var input = new CountingInput(bytes);
      MultipartFile file = mock(MultipartFile.class);
      when(file.getInputStream()).thenReturn(input);
      var values =
          named
              ? EasyExcelUtil.importExcel(file, "fixture", Fixture.class)
              : EasyExcelUtil.importExcel(file, Fixture.class);
      assertEquals(1, values.size());
      assertEquals(1, input.closed);
    }
  }

  @Data
  @ExcelIgnoreUnannotated
  public static class DictionaryFixture {
    @ExcelProperty(value = "字典文本", converter = DictConverter.class)
    @DictKey(type = "fixture_dictionary")
    private String code;

    @ExcelProperty(value = "字典整数", converter = IntegerDictConverter.class)
    @DictKey(type = "fixture_dictionary")
    private Integer number;
  }

  /** Named dictionaries, including Integer fields, really round trip through workbook labels. */
  @Test
  void namedDictionaryRoundTripsWithoutExternalServices() throws Exception {
    try (var dict = mockStatic(DictUtils.class)) {
      dict.when(() -> DictUtils.getLabelMap("fixture_dictionary"))
          .thenReturn(Map.of("0", "正常", "1", "停用"));
      var row = new DictionaryFixture();
      row.setCode("0");
      row.setNumber(1);
      var bytes = EasyExcelUtil.exportToStream("dictionary", List.of(row), DictionaryFixture.class);
      List<Map<Integer, String>> cells =
          EasyExcel.read(new ByteArrayInputStream(bytes)).headRowNumber(0).sheet().doReadSync();
      assertTrue(cells.get(1).containsValue("正常"));
      assertTrue(cells.get(1).containsValue("停用"));
      List<DictionaryFixture> values =
          EasyExcel.read(new ByteArrayInputStream(bytes), DictionaryFixture.class, null)
              .sheet()
              .doReadSync();
      assertEquals("0", values.getFirst().getCode());
      assertEquals(1, values.getFirst().getNumber());
    }
  }

  /** Updating authoritative dictionary cache must not keep a forever-stale JVM label map. */
  @Test
  void dictionaryUpdatesAreVisibleToNextWorkbook() throws Exception {
    var current = new AtomicReference<>(Map.of("0", "原标签"));
    try (var dict = mockStatic(DictUtils.class)) {
      dict.when(() -> DictUtils.getLabelMap("fixture_dictionary"))
          .thenAnswer(invocation -> current.get());
      var row = new DictionaryFixture();
      row.setCode("0");
      EasyExcelUtil.exportToStream("dictionary", List.of(row), DictionaryFixture.class);
      current.set(Map.of("0", "新标签"));
      var bytes = EasyExcelUtil.exportToStream("dictionary", List.of(row), DictionaryFixture.class);
      List<Map<Integer, String>> cells =
          EasyExcel.read(new ByteArrayInputStream(bytes)).headRowNumber(0).sheet().doReadSync();
      assertTrue(cells.get(1).containsValue("新标签"));
      assertFalse(cells.get(1).containsValue("原标签"));
    }
  }

  /** Ambiguous dictionary labels cannot silently choose an arbitrary code on import. */
  @Test
  void duplicateDictionaryLabelsAreRejected() {
    try (var dict = mockStatic(DictUtils.class)) {
      dict.when(() -> DictUtils.getLabelMap("fixture_dictionary"))
          .thenReturn(Map.of("0", "重复", "1", "重复"));
      var buffer = new ByteArrayOutputStream();
      EasyExcel.write(buffer)
          .head(List.of(List.of("字典文本")))
          .sheet()
          .doWrite(List.of(List.of("重复")));
      assertThrows(
          RuntimeException.class,
          () ->
              EasyExcel.read(
                      new ByteArrayInputStream(buffer.toByteArray()), DictionaryFixture.class, null)
                  .sheet()
                  .doReadSync());
    }
  }

  /** A genuine XLSX conversion failure still closes the owned input stream exactly once. */
  @Test
  void failedImportClosesStream() throws Exception {
    var buffer = new ByteArrayOutputStream();
    EasyExcel.write(buffer)
        .head(List.of(List.of("数字状态")))
        .sheet()
        .doWrite(List.of(List.of("invalid-integer")));
    var input = new CountingInput(buffer.toByteArray());
    var file = mock(MultipartFile.class);
    when(file.getInputStream()).thenReturn(input);
    assertThrows(RuntimeException.class, () -> EasyExcelUtil.importExcel(file, Fixture.class));
    assertEquals(1, input.closed);
  }

  /** Sensitive fields and complex role objects must not appear in actual user data workbooks. */
  @Test
  void actualUserDataExcludesCredentialsAndInternalObjects() throws Exception {
    var user = new SysUser();
    user.setUserId(9L);
    user.setUserName("synthetic-user");
    user.setPassword("synthetic-sensitive-marker");
    user.setHistoryPwd("synthetic-history-marker");
    user.setRoles(List.of(new com.twinkle.common.core.domain.entity.SysRole()));
    var bytes = EasyExcelUtil.exportToStream("users", List.of(user), SysUser.class);
    List<Map<Integer, String>> cells =
        EasyExcel.read(new ByteArrayInputStream(bytes)).headRowNumber(0).sheet().doReadSync();
    assertTrue(cells.get(1).containsValue("synthetic-user"));
    assertFalse(cells.toString().contains("synthetic-sensitive-marker"));
    assertFalse(cells.toString().contains("synthetic-history-marker"));
  }

  private static class CountingOutput extends ByteArrayOutputStream {
    int closed;

    /**
     * @throws IOException stream closure failure
     */
    @Override
    public void close() throws IOException {
      closed++;
      super.close();
    }
  }

  private static class CountingInput extends ByteArrayInputStream {
    int closed;

    /**
     * @param bytes synthetic workbook bytes
     */
    CountingInput(byte[] bytes) {
      super(bytes);
    }

    /**
     * @throws IOException stream closure failure
     */
    @Override
    public void close() throws IOException {
      closed++;
      super.close();
    }
  }
}
