package com.twinkle.system.service;

import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.system.domain.BizOperationLog;

import java.util.List;

/**
 * 业务操作日志Service接口
 *
 * @author twinkle
 * @date 2026-10-26
 */
public interface IOperationLogManager {
    /**
     * 记录操作日志
     *
     * @param oldResult        操作前内容
     * @param newResult        操作后内容
     * @param enableOperateLog 日志注解
     */
    public void recordOperationLog(Object oldResult, Object newResult, EnableOperateLog enableOperateLog);


}

