package com.twinkle.common.parser;

import com.twinkle.common.annotation.EnableOperateLog;
import org.aspectj.lang.JoinPoint;


public interface ContentParser {
    /**
     * 获取信息返回查询出的对象
     *
     * @param joinPoint       查询条件的参数
     * @param enableOperateLog 注解
     * @return 获得的结果
     */
    Object getOldResult(JoinPoint joinPoint, EnableOperateLog enableOperateLog);

    /**
     * 获取信息返回查询出的对象
     *
     * @param joinPoint       查询条件的参数
     * @param enableOperateLog 注解
     * @return 获得的结果
     */
    Object getNewResult(JoinPoint joinPoint, EnableOperateLog enableOperateLog);
}

