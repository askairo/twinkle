package com.twinkle.common.utils;

import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.common.utils.spring.SpringUtils;

/**
 * 参数工具类
 *
 * @author twinkle
 */
public class ConfigUtils {

  /**
   * 获取参数缓存
   *
   * @param key 参数键
   * @return dictDatas 字典数据列表
   */
  public static String getConfigCache(String key) {
    return SpringUtils.getBean(RedisCache.class).getCacheObject(getCacheKey(key));
  }

  /**
   * 设置cache key
   *
   * @param configKey 参数键
   * @return 缓存键key
   */
  private static String getCacheKey(String configKey) {
    return CacheConstants.SYS_CONFIG_KEY + configKey;
  }
}

