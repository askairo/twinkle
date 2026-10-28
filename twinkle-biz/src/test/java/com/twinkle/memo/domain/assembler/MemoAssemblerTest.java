package com.twinkle.memo.domain.assembler;

import static org.junit.jupiter.api.Assertions.*;

import com.github.pagehelper.Page;
import com.twinkle.memo.domain.Memo;
import com.twinkle.memo.domain.dto.MemoDTO;
import com.twinkle.memo.domain.dto.MemoQueryDTO;
import java.util.Date;
import org.junit.jupiter.api.Test;

/** 备忘纯转换与分页语义；不启动 Spring。 */
class MemoAssemblerTest {
  @Test
  void createMapsOnlyEditableFields() {
    MemoDTO dto = new MemoDTO();
    dto.setTitle("  hello  ");
    dto.setContent("body");
    dto.setRemark("note");
    Memo entity = MemoAssembler.create(dto);
    assertEquals("hello", entity.getTitle());
    assertEquals("body", entity.getContent());
    assertEquals("note", entity.getRemark());
    assertNull(entity.getId());
    assertNull(entity.getOwnerId());
    assertNull(entity.getCreateId());
  }

  @Test
  void criteriaKeepsKeywordAndTimeBounds() {
    MemoQueryDTO query = new MemoQueryDTO();
    query.setKeyword("  alpha ");
    Date from = new Date(1_700_000_000_000L);
    Date to = new Date(1_700_000_100_000L);
    query.setCreatedFrom(from);
    query.setCreatedTo(to);
    Memo criteria = MemoAssembler.criteria(query);
    assertEquals("alpha", criteria.getSearchValue());
    assertEquals(from, criteria.getParams().get("createdFrom"));
    assertEquals(to, criteria.getParams().get("createdTo"));
  }

  @Test
  void viewsRetainPaginationTotal() {
    Page<Memo> source = new Page<>(2, 10);
    source.setTotal(42);
    Memo row = new Memo();
    row.setId(9L);
    row.setTitle("t");
    row.setOwnerId(1L);
    source.add(row);
    var converted = MemoAssembler.views(source);
    assertInstanceOf(Page.class, converted);
    assertEquals(42, ((Page<?>) converted).getTotal());
    assertEquals("9", converted.get(0).getId());
  }
}
