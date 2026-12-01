package com.twinkle.common.utils.email.send;

import jakarta.mail.internet.MimeMessage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "twinkle.mail.enabled",
    havingValue = "true")
public class EmailUtil {

  @Value("${spring.mail.host}")
  private String host;

  @Value("${spring.mail.port}")
  private int port;

  @Value("${spring.mail.protocol}")
  private String protocol;

  @Value("${spring.mail.properties.mail.smtp.auth}")
  private boolean smtpAuth;

  @Value("${spring.mail.properties.mail.smtp.ssl.enable}")
  private boolean smtpSslEnable;

  @Value("${spring.mail.properties.mail.smtp.starttls.enable}")
  private boolean smtpStartTlsEnable;

  @Value("${spring.mail.properties.mail.smtp.starttls.required}")
  private boolean smtpStartTlsRequired;

  @Autowired private JavaMailSender javaMailSender;

  @Value("${spring.mail.username}")
  private String fromEmail;

  private static final String EMAIL_REGEX =
      "^[a-zA-Z0-9](\\.?[a-zA-Z0-9_\\-+])*@[a-zA-Z0-9\\-]+(\\.[a-zA-Z0-9\\-]+)+$";

  /**
   * 使用正则表达式，校验邮箱格式是否有效 正则表达式
   *
   * @param email 邮箱
   * @return true/false
   */
  public static boolean isEmail(String email) {
    Pattern pattern = Pattern.compile(EMAIL_REGEX);
    Matcher matcher = pattern.matcher(email);
    return matcher.matches();
  }

  /**
   * 通过统一配置账号发送邮件
   *
   * <p>配置文件中需要指定 spring.mail.username spring.mail.password
   *
   * <p>简易版，不发送附件等
   *
   * @param toEmail 收件人邮箱
   * @param subject 邮件标题
   * @param text 邮件正文
   */
  public void sendSimpleMail(String toEmail, String subject, String text) {
    SimpleMailMessage message = new SimpleMailMessage();
    message.setFrom(fromEmail);
    message.setTo(toEmail);
    message.setSubject(subject);
    message.setText(text);
    javaMailSender.send(message);
  }

  /**
   * 发送邮件（支持附件，动态用户名和密码）
   *
   * <p>注意网易邮箱服务器要求邮箱地址和登录账号一致，即username == from
   *
   * @param emailSendRequest 发送参数
   * @return EmailSendResult 发送结果
   */
  public EmailSendResult sendEmail(EmailSendRequest emailSendRequest) {
    JavaMailSenderImpl mailSender =
        createMailSender(emailSendRequest.getUsername(), emailSendRequest.getPassword());
    MimeMessage mimeMessage = mailSender.createMimeMessage();

    try {
      MimeMessageHelper helper =
          new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
      helper.setFrom(emailSendRequest.getFrom());
      helper.setTo(emailSendRequest.getTo());
      helper.setSubject(emailSendRequest.getSubject());
      helper.setText(emailSendRequest.getContent(), false);

      // 附件处理
      if (emailSendRequest.getAttachments() != null
          && !emailSendRequest.getAttachments().isEmpty()) {
        for (File file : emailSendRequest.getAttachments()) {
          helper.addAttachment(file.getName(), file);
        }
      }

      mailSender.send(mimeMessage);
      String messageId = mimeMessage.getMessageID();
      log.info("邮件发送成功 -> 收件人: {}", emailSendRequest.getTo());
      return EmailSendResult.success(messageId);
    } catch (MailSendException e) {
      log.error("邮件发送失败 -> 收件人: {}, 错误: {}", emailSendRequest.getTo(), e.getMessage(), e);
      return EmailSendResult.failure(
          String.format(
              "邮件发送失败 发件人：%s, 收件人: %s, 错误: %s ",
              emailSendRequest.getFrom(), emailSendRequest.getTo(), e.getMessage()));
    } catch (Exception ex) {
      log.error("邮件发送失败 -> 收件人: {}, 错误: {}", emailSendRequest.getTo(), ex.getMessage(), ex);
      return EmailSendResult.failure(
          String.format(
              "邮件发送失败 发件人：%s, 收件人: %s, 错误: %s ",
              emailSendRequest.getFrom(), emailSendRequest.getTo(), ex.getMessage()));
    }
  }

  /** 创建新的 JavaMailSenderImpl */
  private JavaMailSenderImpl createMailSender(String username, String password) {
    JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
    mailSender.setHost(host);
    mailSender.setPort(port);
    mailSender.setProtocol(protocol);
    mailSender.setUsername(username);
    mailSender.setPassword(password);
    mailSender.setDefaultEncoding(StandardCharsets.UTF_8.name());

    Properties props = mailSender.getJavaMailProperties();
    props.put("mail.smtp.auth", smtpAuth);
    props.put("mail.smtp.ssl.enable", smtpSslEnable);
    props.put("mail.smtp.starttls.enable", smtpStartTlsEnable);
    props.put("mail.smtp.starttls.required", smtpStartTlsRequired);

    return mailSender;
  }
}
