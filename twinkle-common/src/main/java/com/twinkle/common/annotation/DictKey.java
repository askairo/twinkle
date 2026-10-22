package com.twinkle.common.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 描述: 字典注解
 *
 * <p>创建日期: 2025/11/29
 *
 * @author dingsheng
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface DictKey {
  /**
   * 字典类型编码
   *
   * @return String
   */
  String type() default "";

  /**
   * 字典键值
   *
   * @return String
   */
  String value() default "";
}

