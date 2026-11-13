package com.twinkle.system.config;

import static org.assertj.core.api.Assertions.assertThat;

import okhttp3.OkHttpClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** Verifies the MinIO OkHttp compatibility bean honors timeouts and back-off. */
class MinioOkHttpCompatibilityConfigurationTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(MinioOkHttpCompatibilityConfiguration.class))
          .withPropertyValues("oss.provider=minio");

  /** Verifies required millisecond timeouts are applied. */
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

  /** Verifies a consumer-provided OkHttpClient is retained. */
  @Test
  void backsOffWhenConsumerProvidesClient() {
    OkHttpClient customClient = new OkHttpClient();

    contextRunner
        .withBean(OkHttpClient.class, () -> customClient)
        .withPropertyValues("http.client.connect-timeout=0", "http.client.read-timeout=1500")
        .run(
            context -> {
              assertThat(context).hasNotFailed().hasSingleBean(OkHttpClient.class);
              assertThat(context.getBean(OkHttpClient.class)).isSameAs(customClient);
            });
  }
}
