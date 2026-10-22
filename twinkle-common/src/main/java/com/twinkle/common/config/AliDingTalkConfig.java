package com.twinkle.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ali-dingtalk")
public class AliDingTalkConfig {
  private Long agentId;
  private String appKey;
  private String appSecret;
}

