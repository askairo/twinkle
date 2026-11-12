package com.twinkle.platform.starter.config;

import com.twinkle.common.config.TwinkleConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/** Binds the {@code twinkle.*} property shell. Upload paths still come from application config. */
@AutoConfiguration
@EnableConfigurationProperties(TwinkleConfig.class)
@ConditionalOnProperty(
    prefix = "twinkle.config",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class TwinklePropertiesAutoConfiguration {}
