package com.twinkle.example;

import static org.junit.jupiter.api.Assertions.*;

import com.github.pagehelper.Page;
import com.twinkle.example.domain.*;
import com.twinkle.example.domain.assembler.ExampleAssembler;
import com.twinkle.example.domain.dto.ExampleDTO;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 资料映射、长ID、分页元数据测试。 */
class ExampleAssemblerTest {
  /** 转换仅保留可编辑字段，不接受身份和业务状态。 */
  @Test
  void normalizationDoesNotInventServerFields() {
    ExampleDTO dto = new ExampleDTO();
    dto.setBizExampleName("  Synthetic supplier  ");
    dto.setCreditCode(" 12345678901234567x ");
    Example row = ExampleAssembler.entity(dto);
    assertEquals("Synthetic supplier", row.getBizExampleName());
    assertEquals("12345678901234567X", row.getCreditCode());
    assertNull(row.getApplicantId());
    assertNull(row.getApprovalStatus());
    assertNull(row.getBizExampleCode());
    dto.setCreditCode(" ");
    assertNull(ExampleAssembler.entity(dto).getCreditCode());
  }

  /** 长ID使用精确十进制字符串。 */
  @Test
  void bigintIdsRemainExact() {
    Example row = new Example();
    row.setId(9007199254740993L);
    row.setApplicantId(9007199254740995L);
    ExampleContact contact = new ExampleContact();
    contact.setId(9007199254740997L);
    var view = ExampleAssembler.view(row, List.of(contact));
    assertEquals("9007199254740993", view.id());
    assertEquals("9007199254740995", view.applicantId());
    assertEquals("9007199254740997", view.contacts().getFirst().id());
  }

  /** 创建摘要规范化空白/代码并绑定提交意图，但不受重试UUID影响。 */
  @Test
  void creationFingerprintBindsIntentAndNormalizedData() {
    ExampleDTO a = new ExampleDTO();
    a.setBizExampleName(" Synthetic ");
    a.setCreditCode("12345678901234567x");
    ExampleDTO b = new ExampleDTO();
    b.setBizExampleName("Synthetic");
    b.setCreditCode("12345678901234567X");
    b.setCreateRequestKey(java.util.UUID.randomUUID().toString());
    assertEquals(ExampleAssembler.creationHash(a, false), ExampleAssembler.creationHash(b, false));
    assertNotEquals(
        ExampleAssembler.creationHash(a, false), ExampleAssembler.creationHash(a, true));
    b.setBizExampleName("Different");
    assertNotEquals(
        ExampleAssembler.creationHash(a, false), ExampleAssembler.creationHash(b, false));
  }

  /** 当前页数量不能覆盖数据库total。 */
  @Test
  void pageTotalSurvivesMapping() {
    Page<Example> page = new Page<>(3, 10);
    page.setTotal(35);
    Example row = new Example();
    row.setId(21L);
    page.add(row);
    var views = ExampleAssembler.views(page);
    assertInstanceOf(Page.class, views);
    assertEquals(35, ((Page<?>) views).getTotal());
    assertEquals(3, ((Page<?>) views).getPageNum());
    assertEquals("21", views.getFirst().id());
  }
}
