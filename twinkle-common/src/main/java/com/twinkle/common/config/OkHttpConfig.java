package com.twinkle.common.config;

import com.twinkle.platform.http.OkHttpClients;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OkHttpConfig {

  @Value("${http.client.connect-timeout}")
  private int connectTimeout;

  @Value("${http.client.read-timeout}")
  private int readTimeout;

  @Bean
  public OkHttpClient okHttpClient() {
    return OkHttpClients.create(connectTimeout, readTimeout);
  }
}
