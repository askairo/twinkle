package com.twinkle.common.utils;

import cn.hutool.core.util.StrUtil;
import com.twinkle.common.annotation.TrimField;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 批量归一化对象列表中的字符串字段。
 *
 * <p>仅处理显式标记了 {@link TrimField} 的字段，避免对普通文本做隐式修改。字段元数据按类缓存，降低批量反射开销。
 */
public final class TrimFieldNormalizer {

  private static final ConcurrentMap<Class<?>, List<TrimFieldMeta>> TRIM_FIELD_CACHE =
      new ConcurrentHashMap<>();

  private TrimFieldNormalizer() {}

  /**
   * 原地归一化对象列表中的目标字段；不创建新列表、不替换元素。
   *
   * @param rows 待处理对象列表，可空
   * @param <T> 对象类型
   */
  public static <T> void normalizeRows(List<T> rows) {
    if (rows == null || rows.isEmpty()) {
      return;
    }
    rows.stream().filter(Objects::nonNull).forEach(TrimFieldNormalizer::normalizeObject);
  }

  /**
   * 原地归一化单个对象中的目标字段。
   *
   * @param target 待处理对象，可空
   */
  public static void normalizeObject(Object target) {
    if (target == null) {
      return;
    }
    for (TrimFieldMeta fieldMeta : getTrimFieldMetas(target.getClass())) {
      try {
        String rawValue = (String) fieldMeta.field().get(target);
        String normalizedValue =
            fieldMeta.nullIfBlank() ? StrUtil.trimToNull(rawValue) : StrUtil.trim(rawValue);
        fieldMeta.field().set(target, normalizedValue);
      } catch (IllegalAccessException ex) {
        throw new IllegalStateException(
            String.format(
                "归一化字段失败: %s#%s", target.getClass().getSimpleName(), fieldMeta.field().getName()),
            ex);
      }
    }
  }

  private static List<TrimFieldMeta> getTrimFieldMetas(Class<?> targetClass) {
    return TRIM_FIELD_CACHE.computeIfAbsent(targetClass, TrimFieldNormalizer::scanTrimFieldMetas);
  }

  private static List<TrimFieldMeta> scanTrimFieldMetas(Class<?> targetClass) {
    List<TrimFieldMeta> fieldMetas = new ArrayList<>();
    Class<?> currentClass = targetClass;
    while (currentClass != null && !Object.class.equals(currentClass)) {
      for (Field field : currentClass.getDeclaredFields()) {
        TrimField annotation = field.getAnnotation(TrimField.class);
        if (annotation == null || !String.class.equals(field.getType())) {
          continue;
        }
        field.setAccessible(true);
        fieldMetas.add(new TrimFieldMeta(field, annotation.nullIfBlank()));
      }
      currentClass = currentClass.getSuperclass();
    }
    return List.copyOf(fieldMetas);
  }

  private record TrimFieldMeta(Field field, boolean nullIfBlank) {}
}
