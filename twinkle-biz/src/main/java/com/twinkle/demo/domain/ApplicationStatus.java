package com.twinkle.demo.domain;

import com.twinkle.common.enums.StatusEnum;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Getter;

/** 通用申请业务状态；供 BizTabFetcher 状态 Tab 与列表筛选对齐。 */
@Getter
public enum ApplicationStatus implements StatusEnum<String> {
  DRAFT("draft", "草稿"),
  IN_REVIEW("in_review", "审批中"),
  RETURNED("returned", "已退回"),
  APPROVED("approved", "已通过"),
  INVALID("invalid", "已作废");

  private final String code;
  private final String desc;

  ApplicationStatus(String code, String desc) {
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

  /** @return 全部合法状态码 */
  public static Set<String> codes() {
    return Arrays.stream(values()).map(ApplicationStatus::getCode).collect(Collectors.toSet());
  }
}
