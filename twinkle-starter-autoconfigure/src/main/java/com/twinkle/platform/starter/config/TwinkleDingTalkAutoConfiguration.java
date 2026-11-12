package com.twinkle.platform.starter.config;

import com.twinkle.common.config.AliDingTalkConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Binds DingTalk settings only when the application opts in. Credentials are not packaged, and
 * message APIs stay in the application.
 */
@AutoConfiguration
@EnableConfigurationProperties(AliDingTalkConfig.class)
@ConditionalOnProperty(
    prefix = "twinkle.integration.dingtalk",
    name = "enabled",
    havingValue = "true")
public class TwinkleDingTalkAutoConfiguration {}
