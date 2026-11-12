package com.twinkle.platform.starter.config;

import com.twinkle.common.config.AliOSSConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Binds Aliyun OSS settings only when the application opts in. Credentials are not packaged, and
 * the system file API stays in the application.
 */
@AutoConfiguration
@EnableConfigurationProperties(AliOSSConfig.class)
@ConditionalOnProperty(
    prefix = "twinkle.integration.alioss",
    name = "enabled",
    havingValue = "true")
public class TwinkleAliOssAutoConfiguration {}
