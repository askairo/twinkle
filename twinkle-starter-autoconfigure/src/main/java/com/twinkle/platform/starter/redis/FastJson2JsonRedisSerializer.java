package com.twinkle.platform.starter.redis;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.filter.Filter;
import java.nio.charset.Charset;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

/**
 * Redis使用FastJson序列化。自动类型前缀由调用方传入，不内置产品或工作流包。
 *
 * @author twinkle
 */
public class FastJson2JsonRedisSerializer<T> implements RedisSerializer<T> {
  public static final Charset DEFAULT_CHARSET = Charset.forName("UTF-8");

  private final Filter autoTypeFilter;

  private Class<T> clazz;

  /**
   * @param clazz root type
   * @param autoTypePrefixes class-name prefixes this application allows; none are implied
   */
  public FastJson2JsonRedisSerializer(Class<T> clazz, String... autoTypePrefixes) {
    super();
    this.clazz = clazz;
    String[] prefixes =
        autoTypePrefixes == null || autoTypePrefixes.length == 0
            ? new String[] {"~"}
            : autoTypePrefixes;
    this.autoTypeFilter = JSONReader.autoTypeFilter(prefixes);
  }

  @Override
  public byte[] serialize(T t) throws SerializationException {
    if (t == null) {
      return new byte[0];
    }
    return JSON.toJSONString(t, JSONWriter.Feature.WriteClassName).getBytes(DEFAULT_CHARSET);
  }

  @Override
  public T deserialize(byte[] bytes) throws SerializationException {
    if (bytes == null || bytes.length <= 0) {
      return null;
    }
    String str = new String(bytes, DEFAULT_CHARSET);

    return JSON.parseObject(str, clazz, autoTypeFilter);
  }
}
