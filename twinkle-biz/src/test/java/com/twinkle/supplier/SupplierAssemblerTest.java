package com.twinkle.supplier;

import static org.junit.jupiter.api.Assertions.*;
import com.github.pagehelper.Page;
import com.twinkle.supplier.domain.*;
import com.twinkle.supplier.domain.assembler.SupplierAssembler;
import com.twinkle.supplier.domain.dto.SupplierDTO;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 资料映射、长ID、分页元数据测试。 */
class SupplierAssemblerTest {
  /** 转换仅保留可编辑字段，不接受身份和业务状态。 */
  @Test void normalizationDoesNotInventServerFields() {
    SupplierDTO dto = new SupplierDTO(); dto.setSupplierName("  Synthetic supplier  "); dto.setCreditCode(" 12345678901234567x ");
    Supplier row = SupplierAssembler.entity(dto);
    assertEquals("Synthetic supplier", row.getSupplierName()); assertEquals("12345678901234567X", row.getCreditCode());
    assertNull(row.getApplicantId()); assertNull(row.getApprovalStatus()); assertNull(row.getSupplierCode());
    dto.setCreditCode(" "); assertNull(SupplierAssembler.entity(dto).getCreditCode());
  }
  /** 长ID使用精确十进制字符串。 */
  @Test void bigintIdsRemainExact() {
    Supplier row = new Supplier(); row.setId(9007199254740993L); row.setApplicantId(9007199254740995L);
    SupplierContact contact = new SupplierContact(); contact.setId(9007199254740997L);
    var view = SupplierAssembler.view(row, List.of(contact));
    assertEquals("9007199254740993", view.id()); assertEquals("9007199254740995", view.applicantId());
    assertEquals("9007199254740997", view.contacts().getFirst().id());
  }
  /** 创建摘要规范化空白/代码并绑定提交意图，但不受重试UUID影响。 */
  @Test void creationFingerprintBindsIntentAndNormalizedData() {
    SupplierDTO a=new SupplierDTO();a.setSupplierName(" Synthetic ");a.setCreditCode("12345678901234567x");
    SupplierDTO b=new SupplierDTO();b.setSupplierName("Synthetic");b.setCreditCode("12345678901234567X");b.setCreateRequestKey(java.util.UUID.randomUUID().toString());
    assertEquals(SupplierAssembler.creationHash(a,false),SupplierAssembler.creationHash(b,false));
    assertNotEquals(SupplierAssembler.creationHash(a,false),SupplierAssembler.creationHash(a,true));
    b.setSupplierName("Different");assertNotEquals(SupplierAssembler.creationHash(a,false),SupplierAssembler.creationHash(b,false));
  }

  /** 当前页数量不能覆盖数据库total。 */
  @Test void pageTotalSurvivesMapping() {
    Page<Supplier> page = new Page<>(3, 10); page.setTotal(35); Supplier row = new Supplier(); row.setId(21L); page.add(row);
    var views = SupplierAssembler.views(page); assertInstanceOf(Page.class, views);
    assertEquals(35, ((Page<?>) views).getTotal()); assertEquals(3, ((Page<?>) views).getPageNum());
    assertEquals("21", views.getFirst().id());
  }
}
