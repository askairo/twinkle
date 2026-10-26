package com.twinkle.common.annotation.field;

import java.lang.annotation.*;

/**
 * 描述: 用于标记字段权限
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FieldPermission {
  String value() default ""; // 字段权限标识 key，例如 "email"
}

