package com.twinkle.common.annotation;


import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
@Documented
public @interface LogField {
    /**
     * 用于标识业务主键
     */
    static final String bizId = "bizId";
    /**
     * 用于标识业务名称
     */
    static final String bizName = "bizName";
    /**
     * 字段名称
     */
    String name() default "";

    /**
     * 字典类型
     */
    String dictType() default "";

    /**
     * 是否List集合对象
     */
    boolean isList() default false;

    String separator() default "";

    /**
     * 是否唯一业务标识
     */
    boolean isBizId() default false;

    boolean isMasterId() default false;
}

