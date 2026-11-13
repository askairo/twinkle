package com.twinkle.common.utils.email.send;

import lombok.Data;

/**
 * 描述: 邮件发送结果
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
public class EmailSendResult {

  private final boolean success;
  private final String message;
  private final String messageId;

  private EmailSendResult(boolean success, String message, String messageId) {
    this.success = success;
    this.message = message;
    this.messageId = messageId;
  }

  public static EmailSendResult success(String messageId) {
    return new EmailSendResult(true, "邮件发送成功", messageId);
  }

  public static EmailSendResult failure(String reason) {
    return new EmailSendResult(false, reason, null);
  }
}
