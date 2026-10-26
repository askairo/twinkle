package com.twinkle.common.async;

import jakarta.annotation.PreDestroy;
import com.twinkle.common.utils.concurrent.DelayedAsyncExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 确保应用退出时能关闭后台线程
 *
 * @author twinkle
 */
@Component
public class ShutdownManager {
  private static final Logger logger = LoggerFactory.getLogger("sys-user");

  /** 在应用销毁时正常结束延迟调度线程池。 */
  @PreDestroy
  public void destroy() {
    shutdownDelayedExecutor();
  }

  /** 等待已提交的延迟任务结束，避免日志任务丢失。 */
  private void shutdownDelayedExecutor() {
    try {
      logger.info("====关闭后台任务任务线程池====");
      DelayedAsyncExecutor.me().shutdown();
    } catch (Exception e) {
      logger.error(e.getMessage(), e);
    }
  }
}

