package com.twinkle.common.config;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

/**
 * 描述: Redis 缓存配置
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Configuration
@EnableCaching
@EnableConfigurationProperties(TwinkleRedisProperties.class)
public class RedisCacheConfig {

  /**
   * Builds the cache manager from application-selected subtype prefixes. Activiti packages and
   * nullable engine caches are not hardcoded.
   *
   * @param redisConnectionFactory isolated Redis connection factory
   * @param properties application Redis allow-list
   * @return Jackson 3 cache manager
   */
  @Bean
  public RedisCacheManager cacheManager(
      RedisConnectionFactory redisConnectionFactory, TwinkleRedisProperties properties) {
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
            // Preserve root type metadata even for final JDK immutable collections such as
            // List.of(...).
            .writer((mapper, value) -> mapper.writerFor(Object.class).writeValueAsBytes(value))
            .build();
    RedisCacheConfiguration valueCache =
        RedisCacheConfiguration.defaultCacheConfig()
            // Do not deserialize legacy cache bytes with a different polymorphic contract.
            // RedisTemplate sessions/configuration keep their existing independent keyspace.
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
        RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(valueCache.disableCachingNullValues());
    if (!nullableCaches.isEmpty()) {
      builder.withInitialCacheConfigurations(nullableCaches);
    }
    return builder.build();
  }
}
