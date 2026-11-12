package com.twinkle.system.config;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * App-local OkHttp bean for MinIO while the platform HTTP plain jar uses RestClient /
 * TwinkleHttpClient under the same {@code twinkle-http-client} GAV.
 *
 * <p>This is an explicit MinIO compatibility extension point, not a reintroduction of the retired
 * {@code twinkle-http-client-spring-boot-starter}. A consumer-provided {@link OkHttpClient} still
 * wins.
 */
@Configuration
@ConditionalOnClass(OkHttpClient.class)
@ConditionalOnProperty(name = "oss.provider", havingValue = "minio")
public class MinioOkHttpCompatibilityConfiguration {

  /**
   * Builds a bounded-timeout OkHttp client for {@link MinioConfig} when the platform aggregate no
   * longer publishes an OkHttp bean.
   *
   * @param connectTimeoutMillis connect timeout from {@code http.client.connect-timeout}
   * @param readTimeoutMillis read timeout from {@code http.client.read-timeout}
   * @return shared OkHttp client for MinIO put/get/presign
   */
  @Bean
  @ConditionalOnMissingBean(OkHttpClient.class)
  public OkHttpClient okHttpClient(
      @Value("${http.client.connect-timeout}") int connectTimeoutMillis,
      @Value("${http.client.read-timeout}") int readTimeoutMillis) {
    if (connectTimeoutMillis < 0 || readTimeoutMillis < 0) {
      throw new IllegalStateException(
          "http.client.connect-timeout and http.client.read-timeout must be >= 0");
    }
    return new OkHttpClient.Builder()
        .connectTimeout(connectTimeoutMillis, TimeUnit.MILLISECONDS)
        .readTimeout(readTimeoutMillis, TimeUnit.MILLISECONDS)
        .build();
  }
}
