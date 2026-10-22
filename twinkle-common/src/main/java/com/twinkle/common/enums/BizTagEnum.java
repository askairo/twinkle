package com.twinkle.common.enums;

import lombok.Getter;

/**
 * 描述: 业务标签枚举
 *
 * <p>创建日期: 2025-08-26
 *
 * @author dingsheng
 */
@Getter
public enum BizTagEnum {
  NEW("new", "新"),
  CUTOVER("cutover", "切"),
  SUPPLEMENT("supplement", "补"),
  OVERDUE("overdue", "逾");

  private final String code;
  private final String desc;

  BizTagEnum(String code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}

