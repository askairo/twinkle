package com.twinkle.bizexample.domain;

import com.twinkle.common.enums.StatusEnum;
import lombok.Getter;

/** 业务功能示例业务状态；供 BizTabFetcher 状态 Tab 计数使用。 */
@Getter
public enum BizExampleApprovalStatus implements StatusEnum<String> {
  DRAFT("draft", "草稿"),
  IN_REVIEW("in_review", "审批中"),
  RETURNED("returned", "已退回"),
  APPROVED("approved", "已通过");

  private final String code;
  private final String desc;

  BizExampleApprovalStatus(String code, String desc) {
    this.code = code;
    this.desc = desc;
  }

  @Override
  public String getCode() {
    return code;
  }

  @Override
  public String getDesc() {
    return desc;
  }
}
