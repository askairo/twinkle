package com.twinkle.demo.domain.assembler;

import static org.junit.jupiter.api.Assertions.*;
import com.github.pagehelper.Page;
import com.twinkle.demo.domain.Application;
import com.twinkle.demo.domain.dto.ApplicationDTO;
import org.junit.jupiter.api.Test;

/** 新示例验证纯转换与分页语义，不启动 Spring。 */
class ApplicationAssemblerTest {
  /** 只转换可编辑字段，身份和状态不能由客户端映射产生。 */
  @Test
  void mapsOnlyEditableFields() {
    ApplicationDTO dto = new ApplicationDTO(); dto.setTitle("  sample  ");
    dto.setReviewer(" reviewer "); dto.setApprover("approver");
    Application entity = ApplicationAssembler.toEntity(dto);
    assertEquals("sample", entity.getTitle()); assertEquals("reviewer", entity.getReviewer());
    assertNull(entity.getApplicantId()); assertNull(entity.getStatus());
  }

  /** 流转换不能把总记录数降成当前页大小。 */
  @Test
  void retainsPaginationMetadata() {
    Page<Application> source = new Page<>(2, 10); source.setTotal(31);
    Application application = new Application(); application.setId(12L); source.add(application);
    var converted = ApplicationAssembler.toVOs(source);
    assertInstanceOf(Page.class, converted); assertEquals(31, ((Page<?>) converted).getTotal());
    assertEquals(2, ((Page<?>) converted).getPageNum()); assertEquals(12L, converted.get(0).getId());
  }
}
