package com.twinkle.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * EasyExcel 读写转换表达式，例如 {@code 0=正常,1=停用}。
 *
 * <p>配合 {@link com.twinkle.common.utils.easyexcel.converter.ReadConverterExpConverter} / {@link
 * com.twinkle.common.utils.easyexcel.converter.IntegerReadConverterExpConverter} 使用。
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ReadConverterExp {

  /** 转换表达式，形如 {@code 0=男,1=女,2=未知} */
  String value();

  /** 多值分隔符 */
  String separator() default ",";
}
