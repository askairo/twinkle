package com.twinkle.common.utils;

import com.twinkle.common.annotation.AggregationType;
import com.twinkle.common.annotation.DateField;
import com.twinkle.common.utils.reflect.ReflectUtils;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * 描述: 聚合工具类
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Slf4j
public class AggregationUtil {

  public static Object aggregWithMetric(List<?> list, String metricKey) {
    if (list == null || list.isEmpty()) {
      return null;
    }

    Class<?> clazz = list.get(0).getClass();
    Field targetField = null;
    AggregationType annotation = null;

    // 获取目标字段及其注解
    for (Field field : clazz.getDeclaredFields()) {
      if (field.getName().equals(metricKey)) {
        targetField = field;
        annotation = field.getAnnotation(AggregationType.class);
        break;
      }
    }

    if (targetField == null || annotation == null) {
      throw new IllegalArgumentException("属性 " + metricKey + " 不存在或未定义聚合类型");
    }

    targetField.setAccessible(true);
    Class<?> fieldType = targetField.getType();

    // 计算汇总
    switch (annotation.value()) {
      case SUM:
        return sumValues(list, targetField, fieldType);
      case AVERAGE:
        return averageValues(list, targetField, fieldType);
      case LATEST:
        return getLatestValue(list, targetField);
      default:
        throw new UnsupportedOperationException("Unsupported aggregation type");
    }
  }

  public static String aggregWithMetricStr(List<?> list, String metricKey) {
    Object obj = aggregWithMetric(list, metricKey);
    return formatValue(obj);
  }

  public static String getFieldValue(final Object obj, final String fieldName) {
    Object result = ReflectUtils.getFieldValue(obj, fieldName);
    return formatValue(result);
  }

  public static <T> T aggreg(List<T> voList, Class<T> clazz) {
    try {
      T resultVo = clazz.getDeclaredConstructor().newInstance();

      Field[] fields = clazz.getDeclaredFields();

      for (Field field : fields) {
        field.setAccessible(true);
        if (field.isAnnotationPresent(AggregationType.class)) {
          try {
            Class<?> fieldType = field.getType();
            Object aggregatedValue = aggregWithMetric(voList, field.getName());
            //            field.set(resultVo, aggregatedValue); TODO
            // 这里当calcMetric计算的值为0的时候，Integer类型会转为Double类型，导致报错，有点奇怪，待跟进
            if (fieldType.equals(Integer.class) && aggregatedValue instanceof Number) {
              field.set(resultVo, ((Number) aggregatedValue).intValue());
            } else if (fieldType.equals(Double.class) && aggregatedValue instanceof Number) {
              field.set(resultVo, ((Number) aggregatedValue).doubleValue());
            } else if (fieldType.equals(Float.class) && aggregatedValue instanceof Number) {
              field.set(resultVo, ((Number) aggregatedValue).floatValue());
            } else if (fieldType.equals(Long.class) && aggregatedValue instanceof Number) {
              field.set(resultVo, ((Number) aggregatedValue).longValue());
            } else if (fieldType.equals(BigDecimal.class)) {
              if (aggregatedValue instanceof BigDecimal) {
                field.set(resultVo, aggregatedValue);
              } else if (aggregatedValue instanceof Number) {
                field.set(resultVo, BigDecimal.valueOf(((Number) aggregatedValue).doubleValue()));
              }
            } else {
              field.set(resultVo, aggregatedValue); // 其他类型直接赋值
            }
          } catch (IllegalAccessException e) {
            log.error("Error setting field value: {}", e.getMessage(), e);
          }
        } else {
          try {
            T sampleObject = voList.get(0); // 获取 List 中的第一个对象
            Object fieldValue = field.get(sampleObject); // 获取该字段的值
            if (fieldValue != null) {
              field.set(resultVo, fieldValue); // 将该值赋给新对象
            }
          } catch (IllegalAccessException e) {
            log.error("Error setting field value: {}", e.getMessage(), e);
          }
        }
      }
      return resultVo;
    } catch (Exception e) {
      log.error("Error processing metrics: {}", e.getMessage(), e);
      return null;
    }
  }

  private static String formatValue(Object value) {
    if (value == null) {
      return "0";
    }
    return String.valueOf(value);
  }

  private static Object sumValues(List<?> list, Field field, Class<?> fieldType) {
    if (fieldType == int.class || fieldType == Integer.class) {
      return list.stream().mapToInt(obj -> getIntValue(obj, field)).sum();
    }
    if (fieldType == long.class || fieldType == Long.class) {
      return list.stream().mapToLong(obj -> getLongValue(obj, field)).sum();
    }
    if (fieldType == double.class
        || fieldType == Double.class
        || fieldType == float.class
        || fieldType == Float.class
        || fieldType == BigDecimal.class) {
      BigDecimal sum =
          list.stream()
              .map(obj -> getBigDecimalValue(obj, field))
              .reduce(BigDecimal.ZERO, BigDecimal::add);
      return sum.setScale(2, RoundingMode.HALF_UP);
    }
    if (fieldType == String.class) {
      return list.stream()
          .map(obj -> getStringValue(obj, field))
          .filter(s -> !s.isEmpty())
          .collect(Collectors.joining(","));
    }
    return null;
  }

  private static Object averageValues(List<?> list, Field field, Class<?> fieldType) {
    long count = list.size();
    if (count == 0) return 0;

    if (fieldType == int.class || fieldType == Integer.class) {
      return list.stream().mapToInt(obj -> getIntValue(obj, field)).average().orElse(0);
    }
    if (fieldType == long.class || fieldType == Long.class) {
      return list.stream().mapToLong(obj -> getLongValue(obj, field)).average().orElse(0);
    }
    if (fieldType == double.class
        || fieldType == Double.class
        || fieldType == float.class
        || fieldType == Float.class
        || fieldType == BigDecimal.class) {
      BigDecimal sum =
          list.stream()
              .map(obj -> getBigDecimalValue(obj, field))
              .reduce(BigDecimal.ZERO, BigDecimal::add);
      return sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }
    return null;
  }

  private static Object getLatestValue(List<?> list, Field targetField) {
    Class<?> clazz = list.get(0).getClass();
    Field dateField = getDateField(clazz); //
    dateField.setAccessible(true);

    return list.stream()
        .max(Comparator.comparing(obj -> parseDate(getStringValue(obj, dateField))))
        .map(obj -> getObjectValue(obj, targetField))
        .orElse(null);
  }

  private static Field getDateField(Class<?> clazz) {
    for (Field field : clazz.getDeclaredFields()) {
      if (field.isAnnotationPresent(DateField.class)) {
        return field; // 找到第一个带 @DateField 的字段
      }
    }
    throw new IllegalArgumentException("未找到 @DateField 标记的时间字段");
  }

  private static LocalDate parseDate(String dateStr) {
    try {
      if (dateStr.matches("\\d{4}-\\d{2}")) {
        dateStr += "-01";
      }
      return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    } catch (Exception e) {
      throw new IllegalArgumentException("无法解析日期格式: " + dateStr, e);
    }
  }

  private static int getIntValue(Object obj, Field field) {
    try {
      Object value = field.get(obj);
      return value == null ? 0 : (Integer) value;
    } catch (IllegalAccessException e) {
      throw new RuntimeException("获取字段值失败", e);
    }
  }

  private static long getLongValue(Object obj, Field field) {
    try {
      Object value = field.get(obj);
      return value == null ? 0L : (Long) value;
    } catch (IllegalAccessException e) {
      throw new RuntimeException("获取字段值失败", e);
    }
  }

  private static BigDecimal getBigDecimalValue(Object obj, Field field) {
    try {
      Object value = field.get(obj);
      return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    } catch (IllegalAccessException e) {
      throw new RuntimeException("获取字段值失败", e);
    }
  }

  private static String getStringValue(Object obj, Field field) {
    try {
      Object value = field.get(obj);
      return value == null ? "" : value.toString();
    } catch (IllegalAccessException e) {
      throw new RuntimeException("获取字段值失败", e);
    }
  }

  private static Object getObjectValue(Object obj, Field field) {
    try {
      return field.get(obj);
    } catch (IllegalAccessException e) {
      throw new RuntimeException("获取字段值失败", e);
    }
  }
}
