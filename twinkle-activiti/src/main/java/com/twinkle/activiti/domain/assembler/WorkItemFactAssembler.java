package com.twinkle.activiti.domain.assembler;

import com.twinkle.activiti.domain.WorkItemFact;
import com.twinkle.activiti.domain.vo.WorkItemFactVO;
import java.util.List;

/** Pure current action projection conversion. */
public final class WorkItemFactAssembler {
  /** No instances. */
  private WorkItemFactAssembler() {}

  /**
   * @param rows grouped active facts @return public minimal facts
   */
  public static List<WorkItemFactVO> views(List<WorkItemFact> rows) {
    return rows.stream()
        .map(row -> new WorkItemFactVO(row.getBizModel(), row.getBizId(), row.getTaskKind()))
        .toList();
  }
}
