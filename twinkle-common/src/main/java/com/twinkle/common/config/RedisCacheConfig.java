package com.twinkle.common.config;

import java.time.Duration;
import java.util.Map;
import java.util.regex.Pattern;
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
public class RedisCacheConfig {

  /**
   * Keeps business null rejection while supporting Activiti's legitimate Optional.empty cache
   * result.
   *
   * @param redisConnectionFactory isolated Redis connection factory
   * @return Jackson 3 cache manager with one explicitly scoped nullable engine cache
   */
  @Bean
  public RedisCacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
    var trustedTypes =
        BasicPolymorphicTypeValidator.builder()
            .allowIfSubType("com.twinkle.")
            .allowIfSubType("org.activiti.spring.process.model.")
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
    RedisCacheConfiguration engineCache =
        RedisCacheConfiguration.defaultCacheConfig()
            // Do not deserialize legacy cache bytes with a different polymorphic contract.
            // RedisTemplate sessions/configuration keep their existing independent keyspace.
            .computePrefixWith(name -> "twinkle:cache:jackson3:v1::" + name + "::")
            .entryTtl(Duration.ofMinutes(10))
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    return RedisCacheManager.builder(redisConnectionFactory)
        .cacheDefaults(engineCache.disableCachingNullValues())
        // Activiti CacheableProcessExtensionRepository unwraps Optional.empty to null.
        .withInitialCacheConfigurations(Map.of("processExtensionsById", engineCache))
        .build();
  }
}
