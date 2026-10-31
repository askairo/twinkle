package com.twinkle.bizexample;

import static org.junit.jupiter.api.Assertions.*;

import com.github.pagehelper.Page;
import com.twinkle.bizexample.domain.*;
import com.twinkle.bizexample.domain.assembler.BizExampleAssembler;
import com.twinkle.bizexample.domain.dto.BizExampleDTO;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 资料映射、长ID、分页元数据测试。 */
class BizExampleAssemblerTest {
  /** 转换仅保留可编辑字段，不接受身份和业务状态。 */
  @Test
  void normalizationDoesNotInventServerFields() {
    BizExampleDTO dto = new BizExampleDTO();
    dto.setBizExampleName("  Synthetic supplier  ");
    dto.setCreditCode(" 12345678901234567x ");
    BizExample row = BizExampleAssembler.entity(dto);
    assertEquals("Synthetic supplier", row.getBizExampleName());
    assertEquals("12345678901234567X", row.getCreditCode());
    assertNull(row.getApplicantId());
    assertNull(row.getApprovalStatus());
    assertNull(row.getBizExampleCode());
    dto.setCreditCode(" ");
    assertNull(BizExampleAssembler.entity(dto).getCreditCode());
  }

  /** 长ID使用精确十进制字符串。 */
  @Test
  void bigintIdsRemainExact() {
    BizExample row = new BizExample();
    row.setId(9007199254740993L);
    row.setApplicantId(9007199254740995L);
    BizExampleContact contact = new BizExampleContact();
    contact.setId(9007199254740997L);
    var view = BizExampleAssembler.view(row, List.of(contact));
    assertEquals("9007199254740993", view.id());
    assertEquals("9007199254740995", view.applicantId());
    assertEquals("9007199254740997", view.contacts().getFirst().id());
  }

  /** 创建摘要规范化空白/代码并绑定提交意图，但不受重试UUID影响。 */
  @Test
  void creationFingerprintBindsIntentAndNormalizedData() {
    BizExampleDTO a = new BizExampleDTO();
    a.setBizExampleName(" Synthetic ");
    a.setCreditCode("12345678901234567x");
    BizExampleDTO b = new BizExampleDTO();
    b.setBizExampleName("Synthetic");
    b.setCreditCode("12345678901234567X");
    b.setCreateRequestKey(java.util.UUID.randomUUID().toString());
    assertEquals(
        BizExampleAssembler.creationHash(a, false), BizExampleAssembler.creationHash(b, false));
    assertNotEquals(
        BizExampleAssembler.creationHash(a, false), BizExampleAssembler.creationHash(a, true));
    b.setBizExampleName("Different");
    assertNotEquals(
        BizExampleAssembler.creationHash(a, false), BizExampleAssembler.creationHash(b, false));
  }

  /** 当前页数量不能覆盖数据库total。 */
  @Test
  void pageTotalSurvivesMapping() {
    Page<BizExample> page = new Page<>(3, 10);
    page.setTotal(35);
    BizExample row = new BizExample();
    row.setId(21L);
    page.add(row);
    var views = BizExampleAssembler.views(page);
    assertInstanceOf(Page.class, views);
    assertEquals(35, ((Page<?>) views).getTotal());
    assertEquals(3, ((Page<?>) views).getPageNum());
    assertEquals("21", views.getFirst().id());
  }
}
