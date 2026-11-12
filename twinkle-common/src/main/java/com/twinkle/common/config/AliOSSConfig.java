package com.twinkle.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Aliyun OSS settings. Bound only when the application enables the integration. */
@Data
@ConfigurationProperties(prefix = "alioss")
public class AliOSSConfig {
  private String endpoint;
  private String endpointPublic;
  private String accessKey;
  private String secretKey;
  private String bucketName;
  private String immProjectName;
  private String immEndpoint;
}
