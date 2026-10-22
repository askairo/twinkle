package com.twinkle.common.annotation;


import java.lang.annotation.*;

/**
 * 日志key注解
 * 用于获取关键字段内容，拼接于日志前面
 * 适用于修改明细内容，例如修改合同明细，用SKU字段来区分修改的哪一条：商品SKU[A12301]
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
@Documented
public @interface LogKeyField {
    /**
     * 字段名称
     */
    String name() default "";
}

