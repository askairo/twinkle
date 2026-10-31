package com.twinkle.common.annotation.field;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.twinkle.common.config.serializer.FieldPermissionJsonSerializer;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import tools.jackson.databind.annotation.JsonSerialize;

@Target({
  ElementType.FIELD,
  ElementType.METHOD,
  ElementType.PARAMETER,
  ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonSerialize(using = FieldPermissionJsonSerializer.class)
public @interface JsonFieldPermission {
  String value() default ""; // 字段权限标识 key，例如 "email"
}
