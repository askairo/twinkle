package com.twinkle.activiti.domain;

import lombok.Data;

/** One currently actionable document, not a historical approval index. */
@Data
public class WorkItemFact {
  private String bizModel;
  private Long bizId;
  private String taskKind;
}
