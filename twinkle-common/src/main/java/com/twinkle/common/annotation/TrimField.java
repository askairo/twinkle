package com.twinkle.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记需要执行字符串归一化的字段。
 *
 * <p>仅作用于 {@link String} 类型字段。配合 {@code TrimFieldNormalizer} 使用时，字段值会先去除前后空格， 并可按配置将空白串转换为 {@code
 * null}。不做全局 String trim，也不替代 DictKey。
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface TrimField {

  /**
   * 是否将空白串转换为 {@code null}。
   *
   * <p>默认开启，适用于单据编号、信用代码等需要按“空值”处理空白输入的场景。
   *
   * @return true 时空白→null；false 时仅 trim，保留空串
   */
  boolean nullIfBlank() default true;
}
