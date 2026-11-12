package com.twinkle.platform.starter.mail;

import static org.assertj.core.api.Assertions.assertThat;

import com.twinkle.common.utils.email.send.EmailUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/** Proves mail utility stays off until the application opts in. */
class TwinkleMailAutoConfigurationTest {
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withUserConfiguration(MailSenderFixture.class)
          .withConfiguration(AutoConfigurations.of(TwinkleMailAutoConfiguration.class));

  /** Disabled by default even when a mail sender exists. */
  @Test
  void mailUtilStaysInactiveWithoutOptIn() {
    runner.run(context -> assertThat(context).doesNotHaveBean(EmailUtil.class));
  }

  /** Opt-in registers the pure mail utility. */
  @Test
  void mailUtilRegistersWhenEnabled() {
    runner
        .withPropertyValues(
            "twinkle.mail.enabled=true",
            "spring.mail.host=127.0.0.1",
            "spring.mail.port=25",
            "spring.mail.protocol=smtp",
            "spring.mail.username=noreply@example.invalid",
            "spring.mail.properties.mail.smtp.auth=false",
            "spring.mail.properties.mail.smtp.ssl.enable=false",
            "spring.mail.properties.mail.smtp.starttls.enable=false",
            "spring.mail.properties.mail.smtp.starttls.required=false")
        .run(context -> assertThat(context).hasSingleBean(EmailUtil.class));
  }

  @Configuration
  static class MailSenderFixture {
    /**
     * @return fixture sender so {@code @ConditionalOnClass(JavaMailSender)} is meaningful
     */
    @Bean
    JavaMailSender javaMailSender() {
      return new JavaMailSenderImpl();
    }
  }
}
