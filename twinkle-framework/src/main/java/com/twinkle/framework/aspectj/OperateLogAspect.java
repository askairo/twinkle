package com.twinkle.framework.aspectj;

import cn.hutool.extra.spring.SpringUtil;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.parser.ContentParser;
import com.twinkle.common.async.AsyncManager;
import com.twinkle.system.async.AsyncFactory;
import com.twinkle.system.service.IOperationLogManager;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class OperateLogAspect {
  private final static Logger logger = LoggerFactory.getLogger(OperateLogAspect.class);
  @Autowired
  IOperationLogManager operationLogManager;

  @Around("@annotation(enableOperateLog)")
  public int around(ProceedingJoinPoint joinPoint, EnableOperateLog enableOperateLog) throws Throwable {
    ContentParser contentParser = SpringUtil.getBean(enableOperateLog.parseClass());

    Object oldResult = null;
    if (BusinessType.UPDATE.equals(enableOperateLog.operateType())||BusinessType.DELETE.equals(enableOperateLog.operateType())) {
      oldResult = contentParser.getOldResult(joinPoint, enableOperateLog);
    }
    joinPoint.proceed();
    Object newResult = null;
    if (!BusinessType.DELETE.equals(enableOperateLog.operateType())) {
       newResult = contentParser.getNewResult(joinPoint, enableOperateLog);
    }

    AsyncManager.me().execute(AsyncFactory.recordOperationLog(oldResult, newResult, enableOperateLog));

    return 1;
  }

}

