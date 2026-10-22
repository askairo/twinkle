package com.twinkle.common.utils;

import cn.hutool.core.collection.CollUtil;
import com.twinkle.common.async.wrapper.AsyncTaskWrapper;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * 描述: 批量任务执行器
 *
 * <p>创建日期: 2025-12-30
 *
 * @author dingsheng
 */
@Slf4j
public class BatchExecutor {

  /**
   * 将 inputList 按 batchSize 分块执行 action
   *
   * @param inputList 执行action的入参
   * @param batchSize 每一次的数量
   * @param action 执行的action
   * @return 成功数量
   */
  public static <T> int processInBatches(
      List<T> inputList, int batchSize, Consumer<List<T>> action) {
    if (CollUtil.isEmpty(inputList)) {
      return 0;
    }
    int total = inputList.size();
    int count = 0;
    for (int start = 0; start < total; start += batchSize) {
      int end = Math.min(start + batchSize, total);
      List<T> batch = inputList.subList(start, end);
      try {
        action.accept(batch);
        count += batch.size();
      } catch (Exception e) {
        log.error("BatchExecutor processInBatches failed", e);
      }
    }
    return count;
  }

  /**
   * 将 inputList 按 batchSize 分块执行 action
   *
   * @param inputList 执行action的入参
   * @param batchSize 每一次的数量
   * @param action 执行的action
   * @return 结果
   */
  public static <T, R> List<R> mapInBatches(
      List<T> inputList, int batchSize, Function<List<T>, List<R>> action) {
    if (CollUtil.isEmpty(inputList)) {
      return Collections.emptyList();
    }
    int total = inputList.size();
    List<R> list = new ArrayList<>(inputList.size());
    for (int start = 0; start < total; start += batchSize) {
      int end = Math.min(start + batchSize, total);
      List<T> batch = inputList.subList(start, end);
      try {
        List<R> result = action.apply(batch);
        if (CollUtil.isNotEmpty(result)) {
          list.addAll(result);
        }
      } catch (Exception e) {
        log.error("BatchExecutor mapInBatches failed", e);
      }
    }
    return list;
  }

  /**
   * 多线程异步分批处理任务，并收集结果。
   *
   * @param inputList 输入数据列表
   * @param batchSize 每批数据量
   * @param action 批次处理逻辑，入参为子列表，返回处理结果列表
   * @param <T> 输入类型
   * @param <R> 返回类型
   * @return 所有批次处理结果的聚合列表
   */
  public static <T, R> List<R> parallelMapInBatches(
      List<T> inputList, int batchSize, Function<List<T>, List<R>> action) {
    if (CollUtil.isEmpty(inputList)) {
      return Collections.emptyList();
    }
    if (inputList.size() <= batchSize) {
      return action.apply(inputList);
    }

    List<AsyncTaskWrapper<List<R>>> tasks = new ArrayList<>();

    for (int start = 0; start < inputList.size(); start += batchSize) {
      int end = Math.min(start + batchSize, inputList.size());
      List<T> batch = inputList.subList(start, end);

      String source = String.format("分页任务：[%d - %d)", start, end);

      tasks.add(AsyncTaskWrapper.of(() -> action.apply(batch), source));
    }

    // 统一并发处理 + 聚合异常
    List<List<R>> partialResults = ContextAwareAsyncExecutor.execute(tasks);

    return partialResults.stream().flatMap(Collection::stream).collect(Collectors.toList());
  }
}

