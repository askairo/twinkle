package com.twinkle.platform.http.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import okhttp3.OkHttpClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class OkHttpClientAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(OkHttpClientAutoConfiguration.class));

  /** Verifies the client uses the existing integer millisecond properties. */
  @Test
  void createsClientWithRequiredMillisecondTimeouts() {
    contextRunner
        .withPropertyValues("http.client.connect-timeout=0", "http.client.read-timeout=1500")
        .run(
            context -> {
              assertThat(context).hasNotFailed().hasSingleBean(OkHttpClient.class);
              OkHttpClient client = context.getBean(OkHttpClient.class);
              assertThat(client.connectTimeoutMillis()).isZero();
              assertThat(client.readTimeoutMillis()).isEqualTo(1500);
            });
  }

  /** Verifies missing required properties still prevent startup. */
  @Test
  void failsWhenRequiredTimeoutPropertiesAreMissing() {
    contextRunner.run(
        context -> {
          assertThat(context).hasFailed();
          assertThat(context.getStartupFailure())
              .hasStackTraceContaining("http.client.connect-timeout");
        });
  }

  /** Verifies a consumer-provided client takes precedence. */
  @Test
  void backsOffWhenConsumerProvidesClient() {
    OkHttpClient customClient = new OkHttpClient();

    contextRunner
        .withBean(OkHttpClient.class, () -> customClient)
        .run(
            context -> {
              assertThat(context).hasNotFailed().hasSingleBean(OkHttpClient.class);
              assertThat(context.getBean(OkHttpClient.class)).isSameAs(customClient);
            });
  }
}
