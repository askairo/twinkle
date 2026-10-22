package com.twinkle.system.domain.dto;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import com.twinkle.common.utils.email.send.EmailSendRequest;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.Builder;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

/**
 * 描述: 邮件发送 DTO
 *
 * <p>创建日期: 2025/7/10
 *
 * @author dingsheng
 */
@Data
@Builder
public class EmailSendDTO {

  /** 业务ID */
  Long bizId;

  /** 业务model */
  String bizModel;

  /** 邮箱客户端账号 */
  String username;

  /** 邮箱客户端授权码 */
  String password;

  /** 发件人邮箱 */
  String from;

  /** 收件人邮箱 */
  List<String> tos;

  /** 邮件标题 */
  String subject;

  /** 邮件内容（纯文本） */
  String content;

  /** 文件ID */
  String fileId;

  /** 文件名 */
  String fileName;

  public List<EmailSendRequest> toEmailSendRequests() {
    validate();
    return tos.stream().map(this::toEmailSendRequest).collect(Collectors.toList());
  }

  /** 数据校验 */
  private void validate() {
    Assert.notNull(bizId, "业务ID不能为空");
    Assert.notBlank(bizModel, "业务模型不能为空");
    Assert.notBlank(username, "邮箱客户端账号不能为空");
    Assert.notBlank(password, "邮箱客户端授权码不能为空");
    Assert.notBlank(from, "发件人邮箱不能为空");
    Assert.notEmpty(tos, "收件人邮箱不能为空");
    Assert.notBlank(subject, "邮件主题不能为空");
    Assert.notBlank(content, "邮件内容不能为空");
  }

  @NotNull
  private EmailSendRequest toEmailSendRequest(String to) {
    EmailSendRequest emailSendRequest = BeanUtil.copyProperties(this, EmailSendRequest.class);
    emailSendRequest.setTo(to);
    emailSendRequest.setMessageId(UUID.randomUUID().toString());
    emailSendRequest.setSubject(
        String.format("%s 【%s】", emailSendRequest.getSubject(), emailSendRequest.getMessageId()));
    // 根据username 获取密码

    return emailSendRequest;
  }
}

