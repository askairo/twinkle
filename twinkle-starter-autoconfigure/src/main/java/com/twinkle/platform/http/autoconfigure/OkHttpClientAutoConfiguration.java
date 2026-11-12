package com.twinkle.platform.http.autoconfigure;

import com.twinkle.platform.http.OkHttpClients;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configures the shared HTTP client from the existing timeout properties.
 *
 * <p>Part of the {@code twinkle-starter} aggregate (always on when OkHttp is present; no feature
 * switch). Prefer depending on {@code com.twinkle.platform:twinkle-starter} rather than the retired
 * independent HTTP starter GAV.
 */
@AutoConfiguration
@ConditionalOnClass(OkHttpClient.class)
public class OkHttpClientAutoConfiguration {

  /**
   * Creates a client when the consumer has not supplied one.
   *
   * @param connectTimeoutMillis required connect timeout in milliseconds
   * @param readTimeoutMillis required read timeout in milliseconds
   * @return the configured HTTP client
   */
  @Bean
  @ConditionalOnMissingBean(OkHttpClient.class)
  public OkHttpClient okHttpClient(
      @Value("${http.client.connect-timeout}") int connectTimeoutMillis,
      @Value("${http.client.read-timeout}") int readTimeoutMillis) {
    return OkHttpClients.create(connectTimeoutMillis, readTimeoutMillis);
  }
}
