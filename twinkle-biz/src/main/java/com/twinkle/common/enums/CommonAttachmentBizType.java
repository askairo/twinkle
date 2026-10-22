package com.twinkle.common.enums;

import lombok.Getter;

/**
 * 通用附件业务类型枚举
 */
@Getter
public enum CommonAttachmentBizType {
  ATTACHMENT("attachment", "附件");

  private final String code;
  private final String desc;

  CommonAttachmentBizType(String code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}


