package com.twinkle.common.annotation;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.parser.ContentParser;
import com.twinkle.common.parser.DefaultContentParser;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface EnableOperateLog {
    /**
     * @return 操作的类型 可以直接调用operateType
     */
    BusinessType operateType() default BusinessType.UPDATE;

    /**
     * @return 获取编辑信息的解析类，目前为使用id获取，复杂的解析需要自己实现，默认不填写
     *       则使用默认解析类
     */
    Class<? extends ContentParser> parseClass() default DefaultContentParser.class;

    /**
     * @return 查询数据库所调用的class文件
     */
    Class<? extends IService> serviceClass() default IService.class;

    /**
     * @return 具体业务模块
     */
    String bizModel() default "";


}

