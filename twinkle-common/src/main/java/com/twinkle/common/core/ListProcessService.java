package com.twinkle.common.core;

import java.util.List;

@FunctionalInterface
public interface ListProcessService<T, V> {

  /**
   * 处理列表
   *
   * <p>根据传入的列表，经过业务处理，返回一个新的列表
   *
   * @param list 传入的列表
   * @return 经过业务逻辑处理后新的列表
   */
  List<V> process(List<T> list);
}

