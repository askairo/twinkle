package com.twinkle.platform.starter.web;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/** Registers the request-URL helper without scanning application controllers. */
@AutoConfiguration
@ConditionalOnClass(ServerConfig.class)
@ConditionalOnProperty(
    prefix = "twinkle.server",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class TwinkleServerAutoConfiguration {

  /**
   * @return server URL helper
   */
  @Bean
  @ConditionalOnMissingBean
  public ServerConfig serverConfig() {
    return new ServerConfig();
  }
}
