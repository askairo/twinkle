package com.twinkle.quartz.util;

import com.twinkle.quartz.domain.SysJob;
import org.quartz.JobExecutionContext;

/**
 * 定时任务处理（允许并发执行）
 *
 * @author twinkle
 */
public class QuartzJobExecution extends AbstractQuartzJob {
  @Override
  protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception {
    Object result = JobInvokeUtil.invokeMethod(sysJob);
    context.setResult(result);
  }
}

