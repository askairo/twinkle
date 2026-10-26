package com.twinkle.common.annotation.field;

import java.lang.annotation.*;

/**
 * 描述: 用于标记接口需要控制字段权限
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnableFieldPermission {}

