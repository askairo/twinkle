package com.twinkle.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 描述: 枚举值跳过统计注解
 *
 * <p>用于标记在Tab标签统计中不需要执行数据库查询的枚举值
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SkipCount {
}

