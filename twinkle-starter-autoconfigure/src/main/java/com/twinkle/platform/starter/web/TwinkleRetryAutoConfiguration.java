package com.twinkle.platform.starter.web;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.retry.annotation.EnableRetry;

/** Enables Spring Retry when the library is present. */
@AutoConfiguration
@EnableRetry
@ConditionalOnClass(EnableRetry.class)
@ConditionalOnProperty(
    prefix = "twinkle.retry",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class TwinkleRetryAutoConfiguration {}
