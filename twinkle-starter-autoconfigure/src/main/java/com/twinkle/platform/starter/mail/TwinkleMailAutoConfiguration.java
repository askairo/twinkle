package com.twinkle.platform.starter.mail;

import com.twinkle.common.utils.email.send.EmailUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * 注册纯邮件发送工具。默认关闭；主站设置 {@code twinkle.mail.enabled=true} 且具备 {@link JavaMailSender}
 * 时生效。系统侧发送记录与表单仍留在应用。
 */
@AutoConfiguration
@ConditionalOnClass(JavaMailSender.class)
@ConditionalOnProperty(prefix = "twinkle.mail", name = "enabled", havingValue = "true")
public class TwinkleMailAutoConfiguration {

  /**
   * @return 邮件发送工具
   */
  @Bean
  @ConditionalOnMissingBean
  public EmailUtil emailUtil() {
    return new EmailUtil();
  }
}
