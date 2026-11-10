package com.twinkle.platform.starter.redis;

import com.twinkle.common.config.TwinkleRedisProperties;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

/**
 * Jackson cache manager. Product and Activiti subtype prefixes are not defaults; the application
 * lists them. JDK containers stay allowed so cache values can round-trip.
 */
@AutoConfiguration
@EnableCaching
@EnableConfigurationProperties(TwinkleRedisProperties.class)
@ConditionalOnClass(RedisConnectionFactory.class)
@ConditionalOnProperty(prefix = "twinkle.redis.cache", name = "enabled", havingValue = "true")
public class TwinkleRedisCacheAutoConfiguration {

  /**
   * @param connectionFactory Redis connection
   * @param properties application-selected allow-list; empty adds no product packages
   * @return cache manager whose null policy follows {@code nullable-cache-names}
   */
  @Bean
  public RedisCacheManager cacheManager(
      RedisConnectionFactory connectionFactory, TwinkleRedisProperties properties) {
    var trustedTypeBuilder = BasicPolymorphicTypeValidator.builder();
    for (String prefix : properties.getCache().getAllowedSubtypes()) {
      if (prefix != null && !prefix.isBlank()) {
        trustedTypeBuilder.allowIfSubType(prefix);
      }
    }
    var trustedTypes =
        trustedTypeBuilder
            .allowIfSubType(
                Pattern.compile(
                    "java\\.util\\.(ArrayList|LinkedList|HashMap|LinkedHashMap|HashSet|LinkedHashSet|TreeMap|TreeSet|Date|Collections\\$[A-Za-z]+|ImmutableCollections\\$[A-Za-z0-9]+)"))
            .allowIfSubType(
                Pattern.compile(
                    "java\\.lang\\.(String|Integer|Long|Boolean|Double|Float|Short|Byte|Character)"))
            .allowIfSubType(Pattern.compile("java\\.math\\.(BigDecimal|BigInteger)"))
            .allowIfSubType(Pattern.compile("org\\.springframework\\.cache\\.support\\.NullValue"))
            .build();
    RedisSerializer<Object> serializer =
        GenericJacksonJsonRedisSerializer.builder()
            .enableDefaultTyping(trustedTypes)
            .enableSpringCacheNullValueSupport()
            .writer((mapper, value) -> mapper.writerFor(Object.class).writeValueAsBytes(value))
            .build();
    RedisCacheConfiguration valueCache =
        RedisCacheConfiguration.defaultCacheConfig()
            .computePrefixWith(name -> "twinkle:cache:jackson3:v1::" + name + "::")
            .entryTtl(Duration.ofMinutes(10))
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    Map<String, RedisCacheConfiguration> nullableCaches = new LinkedHashMap<>();
    for (String cacheName : properties.getCache().getNullableCacheNames()) {
      if (cacheName != null && !cacheName.isBlank()) {
        nullableCaches.put(cacheName, valueCache);
      }
    }
    RedisCacheManager.RedisCacheManagerBuilder builder =
        RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(valueCache.disableCachingNullValues());
    if (!nullableCaches.isEmpty()) {
      builder.withInitialCacheConfigurations(nullableCaches);
    }
    return builder.build();
  }
}
