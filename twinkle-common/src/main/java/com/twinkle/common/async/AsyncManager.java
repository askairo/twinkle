package com.twinkle.common.async;

import java.util.TimerTask;

/**
 * 兼容入口：已迁移到 {@code com.twinkle.common.utils.concurrent.DelayedAsyncExecutor}。
 *
 * <p>保留本类用于兼容历史调用，后续新代码请直接使用新包路径。
 */
@Deprecated
public class AsyncManager {

  private AsyncManager() {}

  private static final AsyncManager ME = new AsyncManager();

  public static AsyncManager me() {
    return ME;
  }

  public void execute(TimerTask task) {
    com.twinkle.common.utils.concurrent.DelayedAsyncExecutor.me().execute(task);
  }

  public void shutdown() {
    com.twinkle.common.utils.concurrent.DelayedAsyncExecutor.me().shutdown();
  }
}

