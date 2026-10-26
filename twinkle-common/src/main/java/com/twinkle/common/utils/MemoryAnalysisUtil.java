package com.twinkle.common.utils;

import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;

/**
 * 描述: 内存工具类
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Slf4j
public class MemoryAnalysisUtil {

  /**
   * 监控内存使用情况
   *
   * @param implName 实现名称
   * @param task 任务
   * @return 任务执行结果
   */
  public <R> R monitorMemory(String implName, Supplier<R> task) {
    var before = usedMemoryBytes();
    var start = System.nanoTime();
    try {
      return task.get();
    } finally {
      var after = usedMemoryBytes();
      var costMs = (System.nanoTime() - start) / 1_000_000;
      var beforeMb = before / (1024 * 1024);
      var afterMb = after / (1024 * 1024);
      var deltaMb = (after - before) / (1024 * 1024);
      log.info(
          "[{}] before={}MB, after={}MB, delta={}MB, cost={}ms",
          implName,
          beforeMb,
          afterMb,
          deltaMb,
          costMs);
    }
  }

  private long usedMemoryBytes() {
    var runtime = Runtime.getRuntime();
    return runtime.totalMemory() - runtime.freeMemory();
  }
}

