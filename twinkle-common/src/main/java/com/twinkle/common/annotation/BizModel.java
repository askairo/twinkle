package com.twinkle.common.annotation;

import java.lang.annotation.*;

/**
 * 描述: 用于标记具体的业务模块
 *
 * <p>创建日期: 2025-08-11
 *
 * @author dingsheng
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface BizModel {
  String value();
}

