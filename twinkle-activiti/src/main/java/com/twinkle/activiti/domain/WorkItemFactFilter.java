package com.twinkle.activiti.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

/** Caller-bound active-task window; no arbitrary subject, model table or SQL. */
@Data
@AllArgsConstructor
public class WorkItemFactFilter {
  private String model;
  private String username;
  private Long userId;
  private long offset;
  private int limit;
}
