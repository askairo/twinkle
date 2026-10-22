package com.twinkle.common.annotation.field;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.twinkle.common.config.serializer.FieldPermissionJsonSerializer;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonSerialize(using = FieldPermissionJsonSerializer.class)
public @interface JsonFieldPermission {
  String value() default ""; // 字段权限标识 key，例如 "email"
}

