package com.twinkle.common.utils.field;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * 描述: 字段处理策略接口
 *
 * <p>创建日期: 2025/05/20
 *
 * @author dingsheng
 */
public interface FieldProcessorStrategy {

  /**
   * 处理字段
   *
   * @param field 字段
   * @param target 目标类
   * @param visited 已访问对象集合
   */
  void process(Field field, Object target, Set<Object> visited);
}

