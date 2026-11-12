package com.twinkle.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * DingTalk settings. Bound only when the application enables the integration. Secrets stay outside
 * the artifact.
 */
@Data
@ConfigurationProperties(prefix = "ali-dingtalk")
public class AliDingTalkConfig {
  private Long agentId;
  private String appKey;
  private String appSecret;
}
