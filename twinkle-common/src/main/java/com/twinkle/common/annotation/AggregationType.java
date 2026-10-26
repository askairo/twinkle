package com.twinkle.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 描述:自定义注解，定义聚合类型
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface AggregationType {
  Type value();

  enum Type {
    SUM, // 求和
    AVERAGE, // 求平均值
    LATEST // 取最新 dateEnd 对应的值
  }
}

