package com.twinkle.common.utils.bean;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;

public class BeanDiffUtil {

  /**
   * 比较 oldBean 和 newBean 的字段差异，返回一个只包含变更字段的新对象
   *
   * @param oldBean 原始对象
   * @param newBean 新对象
   * @param clazz 对象类型
   * @param <T> 泛型对象类型
   * @return 只包含变更字段的对象（用于 Patch/Push 场景）
   */
  public static <T> T diff(T oldBean, T newBean, Class<T> clazz) {
    return diff(oldBean, newBean, clazz, Collections.emptySet());
  }

  /**
   * 比较 oldBean 和 newBean 的字段差异，返回一个包含变更字段和强制字段的新对象
   *
   * @param oldBean 旧对象
   * @param newBean 新对象
   * @param clazz 类型 Class
   * @param forceIncludeFields 即使没变也强制赋值的字段（如 id）
   * @param <T> 泛型类型
   * @return T 只包含变更字段和强制字段的对象
   */
  public static <T> T diff(T oldBean, T newBean, Class<T> clazz, Set<String> forceIncludeFields) {
    try {
      T diffBean = clazz.getDeclaredConstructor().newInstance();
      PropertyDescriptor[] pds =
          Introspector.getBeanInfo(clazz, Object.class).getPropertyDescriptors();

      for (PropertyDescriptor pd : pds) {
        String field = pd.getName();
        Method getter = pd.getReadMethod();
        Method setter = pd.getWriteMethod();

        if (getter == null || setter == null) continue;

        Object oldVal = getter.invoke(oldBean);
        Object newVal = getter.invoke(newBean);

        if (!Objects.equals(oldVal, newVal) || forceIncludeFields.contains(field)) {
          setter.invoke(diffBean, newVal);
        }
      }

      return diffBean;
    } catch (Exception e) {
      throw new RuntimeException("BeanDiff failed", e);
    }
  }

  /**
   * 比较 oldBean 和 newBean 的字段差异，返回一个包含变更字段和强制字段的新对象
   *
   * <p>默认强制包含 id 字段
   *
   * @param oldBean 旧对象
   * @param newBean 新对象
   * @param clazz 类型 Class
   * @param <T> 泛型类型
   * @return T 只包含变更字段和强制字段的对象
   */
  public static <T> T diffForceIncludeId(T oldBean, T newBean, Class<T> clazz) {
    return diff(oldBean, newBean, clazz, Collections.singleton("id"));
  }
}

