package com.twinkle.system.domain;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.annotation.*;
import com.twinkle.common.core.domain.BaseEntity;
import com.twinkle.common.utils.email.read.EmailReadRequest;
import com.twinkle.common.utils.spring.SpringUtils;
import com.twinkle.system.service.IUserExtendPropertyService;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 描述: 邮件发送记录实体 sys_email_send_record
 *
 * <p>创建日期: 2025-07-09
 *
 * @author dingsheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "sys_email_send_record")
public class EmailSendRecord extends BaseEntity {

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 消息ID */
  private String messageId;

  /** 业务ID关联业务主键 */
  private Long bizId;

  /** 业务模块跟实体表名一样，字典：biz_model */
  private String bizModel;

  /** 主题 */
  private String subject;

  /** 内容 */
  private String content;

  /** 发件人 */
  private String sender;

  /** 收件人 */
  private String recipient;

  /** 抄送人 */
  private String cc;

  /** 密送人 */
  private String bcc;

  /** 状态0：失败 1：成功 */
  private Integer status;

  /** 错误信息 */
  private String errorMsg;

  public EmailReadRequest toEmailReadRequest(Integer days) {
    String password =
        SpringUtils.getBean(IUserExtendPropertyService.class).selectEmailClientAuthCode(sender);
    return EmailReadRequest.builder().username(this.sender).password(password).days(days).build();
  }

  public static List<EmailReadRequest> toEmailReadRequestList(
      List<EmailSendRecord> pendingRecords, Integer days) {
    if (CollectionUtil.isEmpty(pendingRecords)) {
      return Collections.emptyList();
    }

    return pendingRecords.stream()
        .collect(Collectors.toMap(EmailSendRecord::getSender, record -> record, (r1, r2) -> r1))
        .values()
        .stream()
        .map(record -> record.toEmailReadRequest(days))
        .collect(Collectors.toList());
  }
}

