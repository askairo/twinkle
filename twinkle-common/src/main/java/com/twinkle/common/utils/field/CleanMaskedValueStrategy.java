package com.twinkle.common.utils.field;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * 描述: 字段清除策略
 *
 * <p>创建日期: 2025/05/23
 *
 * @author dingsheng
 */
public class CleanMaskedValueStrategy implements FieldProcessorStrategy {

  private final String maskedValue;

  public CleanMaskedValueStrategy(String maskedValue) {
    this.maskedValue = maskedValue;
  }

  @Override
  public void process(Field field, Object target, Set<Object> visited) {
    field.setAccessible(true);
    try {
      Object value = field.get(target);
      if (value instanceof String && maskedValue.equals(value)) {
        field.set(target, null);
      }
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }
}

