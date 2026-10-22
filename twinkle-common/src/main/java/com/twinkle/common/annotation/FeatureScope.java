package com.twinkle.common.annotation;

import java.lang.annotation.*;

/**
 * 功能权限过滤注解
 *
 * @author dingsheng
 * @date 2024/07/26
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface FeatureScope {
    /**
     * 权限字符
     */
    public String permission() default "";
}

