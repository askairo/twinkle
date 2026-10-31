package com.twinkle.framework.aspectj;

import cn.hutool.extra.spring.SpringUtil;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.parser.ContentParser;
import com.twinkle.common.utils.concurrent.DelayedAsyncExecutor;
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
  private static final Logger logger = LoggerFactory.getLogger(OperateLogAspect.class);
  @Autowired IOperationLogManager operationLogManager;

  /**
   * 执行业务操作并延迟保存前后快照日志；必须原样返回业务结果，不能丢弃 proceed 返回值。
   *
   * @param joinPoint 业务切点
   * @param enableOperateLog 日志规则
   * @return 被拦截方法的真实返回值（void 时为 null）
   * @throws Throwable 业务执行异常
   */
  @Around("@annotation(enableOperateLog)")
  public Object around(ProceedingJoinPoint joinPoint, EnableOperateLog enableOperateLog)
      throws Throwable {
    ContentParser contentParser = SpringUtil.getBean(enableOperateLog.parseClass());

    Object oldResult = null;
    if (BusinessType.UPDATE.equals(enableOperateLog.operateType())
        || BusinessType.DELETE.equals(enableOperateLog.operateType())) {
      oldResult = contentParser.getOldResult(joinPoint, enableOperateLog);
    }
    Object proceedResult = joinPoint.proceed();
    Object newResult = null;
    if (!BusinessType.DELETE.equals(enableOperateLog.operateType())) {
      newResult = contentParser.getNewResult(joinPoint, enableOperateLog);
    }

    DelayedAsyncExecutor.me()
        .execute(AsyncFactory.recordOperationLog(oldResult, newResult, enableOperateLog));

    return proceedResult;
  }
}
