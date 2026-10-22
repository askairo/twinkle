package com.twinkle.common.core;

@FunctionalInterface
public interface CountQueryService<R, T> {

  /**
   * 根据传入的参数获取对应数量
   *
   * @param r 传入的参数，可能是任意类型
   * @return 返回结果，可能是任意类型，不一定是count数量，有可能是包含total的包装类
   */
  T count(R r);
}

