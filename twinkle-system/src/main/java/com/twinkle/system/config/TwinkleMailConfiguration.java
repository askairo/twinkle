package com.twinkle.system.config;

import com.twinkle.common.utils.email.send.EmailUtil;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * Product-owned mail tool registration. Platform ordinary common does not ship {@link EmailUtil};
 * the out-of-reactor in-repo starter tree is not on the admin classpath after Phase 2/3 consume.
 */
@Configuration
@ConditionalOnClass(JavaMailSender.class)
@ConditionalOnProperty(prefix = "twinkle.mail", name = "enabled", havingValue = "true")
public class TwinkleMailConfiguration {

  /**
   * Registers the product residual {@link EmailUtil} when mail is enabled.
   *
   * @return mail send helper
   */
  @Bean
  @ConditionalOnMissingBean
  public EmailUtil emailUtil() {
    return new EmailUtil();
  }
}
