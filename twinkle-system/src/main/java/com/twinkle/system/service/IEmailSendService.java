package com.twinkle.system.service;

import cn.hutool.core.lang.Assert;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.enums.YesNoState;
import com.twinkle.common.utils.AutoFillUtil;
import com.twinkle.common.utils.email.send.EmailSendRequest;
import com.twinkle.common.utils.email.send.EmailSendResult;
import com.twinkle.common.utils.email.send.EmailUtil;
import com.twinkle.common.utils.file.TempFileHelper;
import com.twinkle.system.domain.EmailSendRecord;
import com.twinkle.system.domain.dto.EmailSendDTO;
import jakarta.validation.constraints.NotNull;
import java.io.File;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述: 系统工具 发送邮件服务
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Slf4j
@Service
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "twinkle.mail.enabled",
    havingValue = "true")
public class IEmailSendService {

  @Autowired private EmailUtil emailUtil;

  @Autowired private IEmailSendRecordService emailSendRecordService;

  public void sendEmail(EmailSendDTO emailSendDTO) {
    List<EmailSendRequest> emailSendRequests = emailSendDTO.toEmailSendRequests();
    emailSendRequests.forEach(item -> doSendEmail(item, null));
  }

  public void sendEmailWithFile(EmailSendDTO emailSendDTO) {
    Assert.notNull(emailSendDTO.getFileId(), "附件 必传");
    Assert.notNull(emailSendDTO.getFileName(), "附件名称 必传");

    List<EmailSendRequest> emailSendRequests = emailSendDTO.toEmailSendRequests();
    // 借助TempFileHelper 创建临时文件并在发送邮件后删除
    TempFileHelper.withTempFileFromOss(
        emailSendDTO.getFileId(),
        emailSendDTO.getFileName(),
        tempFile -> {
          emailSendRequests.forEach(item -> doSendEmail(item, tempFile));
        });
  }

  private void doSendEmail(EmailSendRequest mail, File tempFile) {

    mail.setAttachments(Collections.singletonList(tempFile));

    // 发送邮件
    EmailSendResult sendResult = emailUtil.sendEmail(mail);

    // 添加发送记录
    emailSendRecordService.save(buildSendRecord(mail, sendResult));
  }

  @NotNull
  private static EmailSendRecord buildSendRecord(
      EmailSendRequest mail, EmailSendResult sendResult) {
    EmailSendRecord emailSendRecord = new EmailSendRecord();
    emailSendRecord.setBizId(mail.getBizId());
    emailSendRecord.setBizModel(mail.getBizModel());
    emailSendRecord.setMessageId(mail.getMessageId());
    emailSendRecord.setSubject(mail.getSubject());
    emailSendRecord.setContent(mail.getContent());
    emailSendRecord.setSender(mail.getFrom());
    emailSendRecord.setRecipient(mail.getTo());
    emailSendRecord.setStatus(YesNoState.isYesNo(sendResult.isSuccess()));
    emailSendRecord.setErrorMsg(sendResult.getMessage());
    AutoFillUtil.autoFill(emailSendRecord, BusinessType.INSERT);
    return emailSendRecord;
  }
}
