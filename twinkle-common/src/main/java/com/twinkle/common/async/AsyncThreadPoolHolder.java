package com.twinkle.common.async;

import com.twinkle.common.utils.spring.SpringUtils;
import java.util.concurrent.ExecutorService;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

public class AsyncThreadPoolHolder {

  private static final ThreadPoolTaskExecutor executor;

  static {
    executor = SpringUtils.getBean("threadPoolTaskExecutor");
  }

  public static ExecutorService getExecutor() {
    return executor.getThreadPoolExecutor();
  }
}

