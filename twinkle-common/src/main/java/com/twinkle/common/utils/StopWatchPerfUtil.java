package com.twinkle.common.utils;

import java.util.function.Supplier;
import org.slf4j.Logger;
import org.springframework.util.StopWatch;

/**
 * 描述: StopWatch 性能计时与日志工具
 *
 * <p>创建日期: 2026-04-27
 *
 * @author dingsheng
 */
public final class StopWatchPerfUtil {

  private StopWatchPerfUtil() {}

  /**
   * 创建 StopWatch，自动使用调用方方法引用作为 ID（ClassName#methodName）。
   *
   * @return StopWatch 对象
   */
  public static StopWatch createStopWatch() {
    String id =
        StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
            .walk(
                stream ->
                    stream
                        .skip(1)
                        .findFirst()
                        .map(
                            frame ->
                                frame.getDeclaringClass().getSimpleName()
                                    + "#"
                                    + frame.getMethodName())
                        .orElse("StopWatchPerfUtil"));
    return new StopWatch(id);
  }

  /**
   * 统计指定任务耗时并返回执行结果。
   *
   * @param stopWatch StopWatch 对象
   * @param taskName 任务名称
   * @param supplier 执行逻辑
   * @param <T> 返回类型
   * @return 执行结果
   */
  public static <T> T timeCost(StopWatch stopWatch, String taskName, Supplier<T> supplier) {
    stopWatch.start(taskName);
    try {
      return supplier.get();
    } finally {
      stopWatch.stop();
    }
  }

  /**
   * 输出性能日志，调用方只需传业务上下文文案，totalMs 与 breakdown 由工具统一补齐。
   *
   * @param logger 日志对象
   * @param stopWatch StopWatch 对象
   * @param bizLogPattern 业务日志文案（支持 SLF4J 占位符）
   * @param logArgs 日志参数
   */
  public static void logPerformance(
      Logger logger, StopWatch stopWatch, String bizLogPattern, Object... logArgs) {
    String logPattern = bizLogPattern + ", totalMs={}, breakdown={}";
    Object[] args = new Object[logArgs.length + 2];
    System.arraycopy(logArgs, 0, args, 0, logArgs.length);
    args[logArgs.length] = stopWatch.getTotalTimeMillis();
    args[logArgs.length + 1] = stopWatch.prettyPrint();
    logger.warn(logPattern, args);
  }
}

