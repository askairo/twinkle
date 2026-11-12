package com.twinkle.platform.starter.redis;

import com.twinkle.common.config.TwinkleRedisProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Fastjson RedisTemplate. Auto-type prefixes come only from application properties, not a built-in
 * product whitelist.
 */
@AutoConfiguration
@EnableConfigurationProperties(TwinkleRedisProperties.class)
@ConditionalOnClass(RedisConnectionFactory.class)
@ConditionalOnProperty(prefix = "twinkle.redis.template", name = "enabled", havingValue = "true")
public class TwinkleRedisTemplateAutoConfiguration {

  /**
   * @param connectionFactory Redis connection
   * @param properties application auto-type prefixes
   * @return template using those prefixes and string keys
   */
  @Bean
  @SuppressWarnings({"unchecked", "rawtypes"})
  public RedisTemplate<Object, Object> redisTemplate(
      RedisConnectionFactory connectionFactory, TwinkleRedisProperties properties) {
    RedisTemplate<Object, Object> template = new RedisTemplate<>();
    template.setConnectionFactory(connectionFactory);
    FastJson2JsonRedisSerializer serializer =
        new FastJson2JsonRedisSerializer(
            Object.class, properties.getTemplate().getAutoTypePrefixes().toArray(String[]::new));
    template.setKeySerializer(new StringRedisSerializer());
    template.setValueSerializer(serializer);
    template.setHashKeySerializer(new StringRedisSerializer());
    template.setHashValueSerializer(serializer);
    template.afterPropertiesSet();
    return template;
  }

  /**
   * @return rate-limit script named {@code limitScript}
   */
  @Bean
  public DefaultRedisScript<Long> limitScript() {
    DefaultRedisScript<Long> script = new DefaultRedisScript<>();
    script.setScriptText(limitScriptText());
    script.setResultType(Long.class);
    return script;
  }

  private static String limitScriptText() {
    return "local key = KEYS[1]\n"
        + "local count = tonumber(ARGV[1])\n"
        + "local time = tonumber(ARGV[2])\n"
        + "local current = redis.call('get', key);\n"
        + "if current and tonumber(current) > count then\n"
        + "    return tonumber(current);\n"
        + "end\n"
        + "current = redis.call('incr', key)\n"
        + "if tonumber(current) == 1 then\n"
        + "    redis.call('expire', key, time)\n"
        + "end\n"
        + "return tonumber(current);";
  }
}
