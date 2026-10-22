package com.twinkle.common.enums;

import lombok.Getter;

/** 邮件发送状态枚举 */
@Getter
public enum EmailSendStatus {
  NOT_SENT("notSent", "未发送"),
  SUCCESS("success", "发送成功"),
  FAILED("failed", "发送失败");
  private final String code;
  private final String desc;

  EmailSendStatus(String code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}

