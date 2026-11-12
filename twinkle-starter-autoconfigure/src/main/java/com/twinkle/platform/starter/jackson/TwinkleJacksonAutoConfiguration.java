package com.twinkle.platform.starter.jackson;

import java.util.TimeZone;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;

/** Applies the scaffold timezone policy to Jackson 3. Does not scan mappers. */
@AutoConfiguration
@ConditionalOnClass(JsonMapperBuilderCustomizer.class)
@ConditionalOnProperty(
    prefix = "twinkle.jackson",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class TwinkleJacksonAutoConfiguration {

  /**
   * Uses the JVM default timezone for JSON date fields.
   *
   * @return Jackson 3 mapper customizer
   */
  @Bean
  public JsonMapperBuilderCustomizer twinkleJacksonTimeZoneCustomizer() {
    return builder -> builder.defaultTimeZone(TimeZone.getDefault());
  }
}
