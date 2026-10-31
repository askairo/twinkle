package com.twinkle.common.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.twinkle.common.config.serializer.SensitiveJsonSerializer;
import com.twinkle.common.enums.DesensitizedType;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import tools.jackson.databind.annotation.JsonSerialize;

/**
 * 数据脱敏注解
 *
 * @author twinkle
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@JacksonAnnotationsInside
@JsonSerialize(using = SensitiveJsonSerializer.class)
public @interface Sensitive {
  DesensitizedType desensitizedType();
}
