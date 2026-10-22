package com.twinkle.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口层缓存注解
 *
 * <p>用于在 Controller 接口层快速开启 Redis 缓存。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface InterfaceCache {

  /** 缓存 key 前缀（可选，不填时自动使用 类名.方法名） */
  String keyPrefix() default "";

  /** 过期时间（秒） */
  int ttlSeconds() default 10;

  /** 是否把当前用户名加入缓存 key */
  boolean includeUsername() default true;

  /** 是否把方法入参加入缓存 key */
  boolean includeArgs() default true;
}

