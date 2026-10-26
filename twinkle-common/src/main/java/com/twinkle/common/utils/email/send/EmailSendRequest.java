package com.twinkle.common.utils.email.send;

import java.io.File;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/**
 * 描述: 邮件发送 DTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
public class EmailSendRequest {

  /** 业务id */
  Long bizId;

  /** 业务Model */
  String bizModel;

  /** 邮件ID */
  String messageId;

  /** 邮箱客户端账号 */
  String username;

  /** 邮箱客户端授权码 */
  String password;

  /** 发件人邮箱 */
  String from;

  /** 收件人邮箱 */
  String to;

  /** 邮件标题 */
  String subject;

  /** 邮件内容（纯文本） */
  String content;

  /** 附件 */
  List<File> attachments;
}

