package com.twinkle.common.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.twinkle.common.annotation.TrimField;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TrimField 仅清洗标注字段：空白→null，未标注不变。 */
class TrimFieldNormalizerTest {

  @Test
  @DisplayName("空白与纯空格编号收成 null；非空白 trim；未标注字段不变")
  void normalizeObject_shouldNormalizeOnlyAnnotatedFields() {
    DemoWriteRow row = new DemoWriteRow();
    row.setCreditCode("   ");
    row.setCreateRequestKey("  req-001  ");
    row.setRemark("  keep spaces  ");
    row.setBizExampleName("  Acme  ");

    TrimFieldNormalizer.normalizeObject(row);

    assertNull(row.getCreditCode());
    assertEquals("req-001", row.getCreateRequestKey());
    assertEquals("  keep spaces  ", row.getRemark());
    assertEquals("  Acme  ", row.getBizExampleName());
  }

  @Test
  @DisplayName("nullIfBlank=false 时仅 trim，空白保留为空串")
  void normalizeObject_shouldTrimOnlyWhenNullIfBlankDisabled() {
    KeepBlankRow row = new KeepBlankRow();
    row.setCode("   ");
    row.setName("  n  ");

    TrimFieldNormalizer.normalizeObject(row);

    assertEquals("", row.getCode());
    assertEquals("n", row.getName());
  }

  @Test
  @DisplayName("normalizeRows 原地清洗列表，忽略 null 元素")
  void normalizeRows_shouldNormalizeInPlace() {
    DemoWriteRow first = new DemoWriteRow();
    first.setCreditCode("  AB  ");
    DemoWriteRow second = new DemoWriteRow();
    second.setCreditCode("   ");
    List<DemoWriteRow> rows = new ArrayList<>(Arrays.asList(first, null, second));

    TrimFieldNormalizer.normalizeRows(rows);

    assertEquals("AB", first.getCreditCode());
    assertNull(second.getCreditCode());
    assertNull(rows.get(1));
  }

  @Test
  @DisplayName("null 目标与空列表无副作用")
  void normalize_shouldNoopOnNullOrEmpty() {
    TrimFieldNormalizer.normalizeObject(null);
    TrimFieldNormalizer.normalizeRows(null);
    TrimFieldNormalizer.normalizeRows(List.of());
  }

  private static class DemoWriteRow {
    @TrimField private String creditCode;
    @TrimField private String createRequestKey;
    private String remark;
    private String bizExampleName;

    String getCreditCode() {
      return creditCode;
    }

    void setCreditCode(String creditCode) {
      this.creditCode = creditCode;
    }

    String getCreateRequestKey() {
      return createRequestKey;
    }

    void setCreateRequestKey(String createRequestKey) {
      this.createRequestKey = createRequestKey;
    }

    String getRemark() {
      return remark;
    }

    void setRemark(String remark) {
      this.remark = remark;
    }

    String getBizExampleName() {
      return bizExampleName;
    }

    void setBizExampleName(String bizExampleName) {
      this.bizExampleName = bizExampleName;
    }
  }

  private static class KeepBlankRow {
    @TrimField(nullIfBlank = false)
    private String code;

    @TrimField(nullIfBlank = false)
    private String name;

    String getCode() {
      return code;
    }

    void setCode(String code) {
      this.code = code;
    }

    String getName() {
      return name;
    }

    void setName(String name) {
      this.name = name;
    }
  }
}
