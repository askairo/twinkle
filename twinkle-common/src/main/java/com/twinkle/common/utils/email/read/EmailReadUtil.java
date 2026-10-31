package com.twinkle.common.utils.email.read;

import cn.hutool.core.util.StrUtil;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.search.ComparisonTerm;
import jakarta.mail.search.ReceivedDateTerm;
import jakarta.mail.search.SearchTerm;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "twinkle.mail.enabled",
    havingValue = "true")
public class EmailReadUtil {

  @Value("${mail.store.protocol}")
  private String mailProtocol;

  @Value("${mail.imap.host}")
  private String host;

  @Value("${mail.imap.port}")
  private String port;

  @Value("${mail.imap.ssl.enable}")
  private String sslEnabled;

  /**
   * 获取所有邮箱文件夹
   *
   * @param request 入参
   * @return 所有邮箱文件夹
   */
  public List<String> fetchAllFolders(EmailReadRequest request) {
    List<String> folderNames = new ArrayList<>();
    try {
      Properties props = new Properties();
      props.setProperty("mail.store.protocol", mailProtocol);
      props.setProperty("mail.imap.host", host);
      props.setProperty("mail.imap.port", port);
      props.setProperty("mail.imap.ssl.enable", sslEnabled);

      Session session = Session.getInstance(props);
      Store store = session.getStore(mailProtocol);
      store.connect(request.getUsername(), request.getPassword());

      Folder[] folders = store.getDefaultFolder().list("*");

      for (Folder folder : folders) {
        folderNames.add(folder.getFullName());
      }

      store.close();
    } catch (Exception e) {
      log.error("获取文件夹列表失败：{}", e.getMessage(), e);
    }
    return folderNames;
  }

  /**
   * 获取邮件列表，并提取推荐邮件列表
   *
   * <p>INBOX表示收件箱
   *
   * @param request 入参
   * @return 邮件列表
   * @throws MessagingException 邮件异常
   */
  public List<FailedMail> fetchFailedMails(EmailReadRequest request) throws Exception {
    Properties props = new Properties();
    props.setProperty("mail.store.protocol", mailProtocol);
    props.setProperty("mail.imap.host", host);
    props.setProperty("mail.imap.port", port);
    props.setProperty("mail.imap.ssl.enable", sslEnabled);

    Session session = Session.getInstance(props);
    Store store = session.getStore(mailProtocol);
    store.connect(request.getUsername(), request.getPassword());

    Folder inbox = store.getFolder("INBOX");
    inbox.open(Folder.READ_ONLY);

    // 最近 N 天
    Calendar cal = Calendar.getInstance();
    cal.add(Calendar.DAY_OF_MONTH, -request.getDays());
    Date startDate = cal.getTime();
    SearchTerm timeTerm = new ReceivedDateTerm(ComparisonTerm.GE, startDate);

    // 获取邮件列表
    Message[] messages = inbox.search(timeTerm);
    log.info("{} 最近 {} 天内找到邮件: {}", request.getUsername(), request.getDays(), messages.length);

    // 提取失败邮件failedMails
    List<FailedMail> failedMails = extractFailedMails(messages);

    inbox.close(false);
    store.close();

    return failedMails;
  }

  /**
   * 提取推荐FailedMail列表
   *
   * @param messages 邮件列表
   * @return 邮件列表
   */
  private List<FailedMail> extractFailedMails(Message[] messages) throws Exception {
    if (messages.length < 1) {
      return Collections.emptyList();
    }

    List<FailedMail> failedMails = new ArrayList<>();
    for (Message msg : messages) {
      FailedMail failedMail = extractFailedMail(msg);
      if (failedMail != null) {
        failedMails.add(failedMail);
      }
    }
    return failedMails;
  }

  /**
   * 提取退信
   *
   * @param msg 邮件
   * @return 退信
   * @throws Exception 错误
   */
  private FailedMail extractFailedMail(Message msg) throws Exception {
    if (msg.getSubject() != null && !msg.getSubject().contains("系统退信")) {
      return null;
    }

    // 提取业务唯一标识
    //    String messageId = extractMessageId(msg);

    // 提取邮件内容
    String content = getTextFromMessage(msg);

    String messageId = extractMessageIdFromContent(content);
    if (StrUtil.isBlank(messageId)) {
      return null;
    }
    log.info("邮件标题：{}", msg.getSubject());
    log.info("邮件正文：{}", content);

    // 提取退信原因
    String bounceReason = extractBounceReason(content, "退信原因：", "建议解决方案：");

    return new FailedMail(messageId, bounceReason);
  }

  /**
   * 提取业务唯一标识
   *
   * <p>Message-ID 在send后生成存储到业务数据中，然后在提取用来与业务数据做关联
   *
   * @param msg msg
   * @return 业务唯一标识
   * @throws MessagingException 邮件异常
   */
  private String extractMessageId(Message msg) throws MessagingException {
    String[] ids = msg.getHeader("Message-ID");
    return ids[0];
  }

  /**
   * 提取业务唯一标识
   *
   * <p>Message-ID 在send后生成存储到业务数据中，然后在提取用来与业务数据做关联
   *
   * @param content 邮件内容
   * @return 业务唯一标识
   */
  private String extractMessageIdFromContent(String content) {
    if (StrUtil.isBlank(content)) {
      return null;
    }

    // 查找最后一对【...】
    int left = content.lastIndexOf('【');
    int right = content.lastIndexOf('】');

    if (left >= 0 && right > left) {
      String messageId = content.substring(left + 1, right).trim();
      return StrUtil.isNotBlank(messageId) ? messageId : null;
    }

    // 没找到合法的 messageId
    return null;
  }

  /**
   * 提取退回原因
   *
   * @param content 邮件内容
   * @param startWord 开始标识
   * @param endWord 结束标识
   * @return 退回原因
   */
  public static String extractBounceReason(String content, String startWord, String endWord) {
    // 先找“退信原因：”
    int idx = content.indexOf(startWord);
    if (idx >= 0) {
      int start = idx + startWord.length();

      // 从 start 开始，到 "建议解决方案" 结束
      int end = content.indexOf(endWord, start);
      if (end < 0) end = content.length();

      String reasonLine = content.substring(start, end).trim();

      // 去掉HTML标签
      reasonLine = reasonLine.replaceAll("<[^>]*>", "").trim();

      return reasonLine;
    }

    return content;
  }

  /**
   * 从邮件message中获取邮件内容
   *
   * @param message 邮件message
   * @return 邮件内容
   * @throws Exception 获取邮件内容异常
   */
  public static String getTextFromMessage(Message message) throws Exception {
    if (message.isMimeType("text/plain")) {
      return message.getContent().toString();
    } else if (message.isMimeType("multipart/*")) {
      MimeMultipart mimeMultipart = (MimeMultipart) message.getContent();
      return getTextFromMimeMultipart(mimeMultipart);
    }
    return "";
  }

  /**
   * 提取multipart类型的邮件内容
   *
   * @param mimeMultipart mimeMultipart格式的邮件
   * @return 邮件内容
   * @throws Exception 异常信息
   */
  private static String getTextFromMimeMultipart(MimeMultipart mimeMultipart) throws Exception {
    StringBuilder result = new StringBuilder();
    int count = mimeMultipart.getCount();
    for (int i = 0; i < count; i++) {
      BodyPart bodyPart = mimeMultipart.getBodyPart(i);
      if (bodyPart.isMimeType("text/plain")) {
        result.append(bodyPart.getContent());
      } else if (bodyPart.isMimeType("text/html")) {
        // 如果需要，也可以获取html内容，或忽略
      } else if (bodyPart.getContent() instanceof MimeMultipart) {
        result.append(getTextFromMimeMultipart((MimeMultipart) bodyPart.getContent()));
      }
    }
    return result.toString();
  }
}
