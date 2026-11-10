package com.twinkle.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.twinkle.platform.http.autoconfigure.OkHttpClientAutoConfiguration;
import okhttp3.OkHttpClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class OkHttpStarterConsumerTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(OkHttpClientAutoConfiguration.class));

  /** Verifies the remote starter supplies the client with existing timeout properties. */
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

  /** Verifies missing required properties still prevent client creation. */
  @Test
  void failsWhenRequiredTimeoutPropertiesAreMissing() {
    contextRunner.run(
        context -> {
          assertThat(context).hasFailed();
          assertThat(context.getStartupFailure())
              .hasStackTraceContaining("http.client.connect-timeout");
        });
  }

  /** Verifies a consumer-provided bean is retained without timeout properties. */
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
