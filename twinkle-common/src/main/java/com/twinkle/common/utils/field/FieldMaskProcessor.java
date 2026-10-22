package com.twinkle.common.utils.field;

import com.twinkle.common.annotation.field.FieldPermission;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;

/**
 * 描述: 字段遮掩处理器
 *
 * <p>创建日期: 2025/05/23
 *
 * @author dingsheng
 */
public class FieldMaskProcessor {

  /**
   * 清理掩码值
   *
   * @param obj object
   * @param maskedValue 掩码值
   */
  public static void cleanMaskedValues(Object obj, String maskedValue) {
    process(obj, new CleanMaskedValueStrategy(maskedValue));
  }

  /**
   * 隐藏字段为掩码值
   *
   * @param obj object
   * @param allowedFields 字段权限key
   * @param maskValue 掩码值
   */
  public static void maskFields(Object obj, Set<String> allowedFields, Object maskValue) {
    maskFields(
        obj, allowedFields, maskValue, null, null, null, null, null, null, false);
  }

  /**
   * 隐藏字段为掩码值（支持所属人权限）
   *
   * @param obj object
   * @param allowedFields 字段权限key
   * @param maskValue 掩码值
   * @param currentUserId 当前登录用户ID
   * @param currentUserName 当前登录用户名
   * @param currentNickName 当前登录用户昵称
   * @param subordinateUserIds 当前登录用户直属下属ID集合
   * @param subordinateUserNames 当前登录用户直属下属用户名集合
   * @param subordinateNickNames 当前登录用户直属下属昵称集合
   * @param includeLeader 是否包含直属领导匹配
   */
  public static void maskFields(
      Object obj,
      Set<String> allowedFields,
      Object maskValue,
      Long currentUserId,
      String currentUserName,
      String currentNickName,
      Set<Long> subordinateUserIds,
      Set<String> subordinateUserNames,
      Set<String> subordinateNickNames,
      boolean includeLeader) {
    if(allowedFields.size() == 1 &&  allowedFields.contains("*")){
      return;
    }
    process(
        obj,
        new FieldMaskStrategy(
            allowedFields,
            maskValue,
            currentUserId,
            currentUserName,
            currentNickName,
            subordinateUserIds,
            subordinateUserNames,
            subordinateNickNames,
            includeLeader));
  }

  private static void process(Object obj, FieldProcessorStrategy strategy) {
    Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
    doProcess(obj, strategy, visited);
  }

  private static void doProcess(Object obj, FieldProcessorStrategy strategy, Set<Object> visited) {
    if (obj == null || visited.contains(obj)) return;
    visited.add(obj);

    Class<?> clazz = obj.getClass();

    if (isSimpleType(clazz)) return;
    if (clazz.isArray()) {
      processArray(obj, strategy, visited);
    } else if (Collection.class.isAssignableFrom(clazz)) {
      processCollection((Collection<?>) obj, strategy, visited);
    } else if (Map.class.isAssignableFrom(clazz)) {
      processMap((Map<?, ?>) obj, strategy, visited);
    } else {
      processObjectFields(obj, strategy, visited);
    }
  }

  private static void processArray(
      Object array, FieldProcessorStrategy strategy, Set<Object> visited) {
    int length = Array.getLength(array);
    for (int i = 0; i < length; i++) {
      Object element = Array.get(array, i);
      doProcess(element, strategy, visited);
    }
  }

  private static void processCollection(
      Collection<?> collection, FieldProcessorStrategy strategy, Set<Object> visited) {
    for (Object element : collection) {
      doProcess(element, strategy, visited);
    }
  }

  private static void processMap(
      Map<?, ?> map, FieldProcessorStrategy strategy, Set<Object> visited) {
    for (Map.Entry<?, ?> entry : map.entrySet()) {
      doProcess(entry.getValue(), strategy, visited);
    }
  }

  private static void processObjectFields(
      Object obj, FieldProcessorStrategy strategy, Set<Object> visited) {
    for (Field field : getAllFields(obj.getClass())) {
      if (isJdkField(field)) {
        continue; // 跳过 JDK 自带的字段，防止反射异常
      }
      field.setAccessible(true);
      try {
        Object value = field.get(obj);
        doProcess(value, strategy, visited);
        if (shouldSkip(field)) continue;
        strategy.process(field, obj, visited);
      } catch (IllegalAccessException e) {
        throw new RuntimeException(e);
      }
    }
  }

  private static boolean isJdkField(Field field) {
    return field.getDeclaringClass().getName().startsWith("java.")
           || field.getDeclaringClass().getName().startsWith("sun.");
  }

  private static List<Field> getAllFields(Class<?> type) {
    List<Field> fields = new ArrayList<>();
    while (type != null && type != Object.class) {
      fields.addAll(Arrays.asList(type.getDeclaredFields()));
      type = type.getSuperclass();
    }
    return fields;
  }

  private static boolean isSimpleType(Class<?> clazz) {
    return clazz.isPrimitive()
        || clazz == String.class
        || Number.class.isAssignableFrom(clazz)
        || Boolean.class == clazz
        || Character.class == clazz
        || clazz.isEnum();
  }

  private static boolean shouldSkip(Field field) {
    FieldPermission ann = field.getAnnotation(FieldPermission.class);
    return ann == null;
  }
}

