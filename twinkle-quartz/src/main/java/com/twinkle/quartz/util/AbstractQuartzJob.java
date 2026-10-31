package com.twinkle.quartz.util;

import com.twinkle.common.constant.Constants;
import com.twinkle.common.constant.ScheduleConstants;
import com.twinkle.common.utils.ExceptionUtil;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.bean.BeanUtils;
import com.twinkle.common.utils.spring.SpringUtils;
import com.twinkle.quartz.domain.SysJob;
import com.twinkle.quartz.domain.SysJobLog;
import com.twinkle.quartz.service.ISysJobLogService;
import java.util.Date;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 抽象quartz调用
 *
 * @author twinkle
 */
public abstract class AbstractQuartzJob implements Job {
  private static final Logger log = LoggerFactory.getLogger(AbstractQuartzJob.class);

  /** 线程本地变量 */
  private static final ThreadLocal<SysJobLog> threadLocal = new ThreadLocal<>();

  @Override
  public void execute(JobExecutionContext context) throws JobExecutionException {
    SysJob sysJob = new SysJob();
    BeanUtils.copyBeanProp(
        sysJob, context.getMergedJobDataMap().get(ScheduleConstants.TASK_PROPERTIES));
    try {
      before(context, sysJob);
      doExecute(context, sysJob);
      after(context, sysJob, null);
    } catch (Exception e) {
      log.error("任务执行异常  - ：", e);
      after(context, sysJob, e);
    }
  }

  /**
   * 执行前
   *
   * @param context 工作执行上下文对象
   * @param sysJob 系统计划任务
   */
  protected void before(JobExecutionContext context, SysJob sysJob) {
    final SysJobLog sysJobLog = new SysJobLog();
    sysJobLog.setJobName(sysJob.getJobName());
    sysJobLog.setJobGroup(sysJob.getJobGroup());
    sysJobLog.setInvokeTarget(sysJob.getInvokeTarget());
    sysJobLog.setStartTime(new Date());
    sysJobLog.setStatus(Constants.DOING);
    SpringUtils.getBean(ISysJobLogService.class).addJobLog(sysJobLog);
    threadLocal.set(sysJobLog);
  }

  /**
   * 执行后
   *
   * @param context 工作执行上下文对象
   * @param sysJob 系统计划任务
   */
  protected void after(JobExecutionContext context, SysJob sysJob, Exception e) {
    SysJobLog sysJobLog = threadLocal.get();
    threadLocal.remove();
    sysJobLog.setStopTime(new Date());
    long runMs = sysJobLog.getStopTime().getTime() - sysJobLog.getStartTime().getTime();
    StringBuilder msgBuilder = new StringBuilder();
    msgBuilder.append(String.format("总共耗时：%s毫秒%n", runMs));
    if (context.getResult() != null) {
      msgBuilder.append(String.format("返回值：%s", context.getResult()));
    }
    sysJobLog.setJobMessage(msgBuilder.toString());
    if (e != null) {
      sysJobLog.setStatus(Constants.FAIL);
      String errorMsg = StringUtils.substring(ExceptionUtil.getExceptionMessage(e), 0, 2000);
      sysJobLog.setExceptionInfo(errorMsg);
    } else {
      sysJobLog.setStatus(Constants.SUCCESS);
    }

    // 写入数据库当中
    SpringUtils.getBean(ISysJobLogService.class).updateJobLog(sysJobLog);
  }

  /**
   * 执行方法，由子类重载
   *
   * @param context 工作执行上下文对象
   * @param sysJob 系统计划任务
   * @throws Exception 执行过程中的异常
   */
  protected abstract void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception;
}
