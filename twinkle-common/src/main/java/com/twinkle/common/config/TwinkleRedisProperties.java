package com.twinkle.common.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Redis cache and template type allow-lists. Product and workflow packages are not defaults; each
 * application lists the prefixes it needs.
 */
@ConfigurationProperties(prefix = "twinkle.redis")
public class TwinkleRedisProperties {

  private final Cache cache = new Cache();
  private final Template template = new Template();

  /**
   * @return Jackson cache allow-list and nullable cache names
   */
  public Cache getCache() {
    return cache;
  }

  /**
   * @return RedisTemplate auto-type prefixes
   */
  public Template getTemplate() {
    return template;
  }

  /** Jackson polymorphic cache policy. */
  public static class Cache {
    private List<String> allowedSubtypes = new ArrayList<>();
    private List<String> nullableCacheNames = new ArrayList<>();

    /**
     * @return extra subtype prefixes such as {@code com.twinkle.}; empty means none
     */
    public List<String> getAllowedSubtypes() {
      return allowedSubtypes;
    }

    /**
     * @param allowedSubtypes application-selected subtype prefixes
     */
    public void setAllowedSubtypes(List<String> allowedSubtypes) {
      this.allowedSubtypes = allowedSubtypes == null ? new ArrayList<>() : allowedSubtypes;
    }

    /**
     * @return cache names that may store a null value
     */
    public List<String> getNullableCacheNames() {
      return nullableCacheNames;
    }

    /**
     * @param nullableCacheNames cache names allowed to store null
     */
    public void setNullableCacheNames(List<String> nullableCacheNames) {
      this.nullableCacheNames = nullableCacheNames == null ? new ArrayList<>() : nullableCacheNames;
    }
  }

  /** Fastjson RedisTemplate auto-type policy. */
  public static class Template {
    private List<String> autoTypePrefixes = new ArrayList<>();

    /**
     * @return class-name prefixes accepted by the template serializer
     */
    public List<String> getAutoTypePrefixes() {
      return autoTypePrefixes;
    }

    /**
     * @param autoTypePrefixes application-selected class-name prefixes
     */
    public void setAutoTypePrefixes(List<String> autoTypePrefixes) {
      this.autoTypePrefixes = autoTypePrefixes == null ? new ArrayList<>() : autoTypePrefixes;
    }
  }
}
