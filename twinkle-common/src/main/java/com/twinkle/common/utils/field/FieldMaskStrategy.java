package com.twinkle.common.utils.field;

import com.twinkle.common.annotation.field.OwnerUser;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.annotation.field.FieldPermission;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

/**
 * 描述: 字段脱敏策略
 *
 * <p>创建日期: 2025/05/23
 *
 * @author dingsheng
 */
public class FieldMaskStrategy implements FieldProcessorStrategy {

  private final Set<String> allowed;
  private final Object maskValue;
  private final Long currentUserId;
  private final String currentUserName;
  private final String currentNickName;
  private final Set<Long> subordinateUserIds;
  private final Set<String> subordinateUserNames;
  private final Set<String> subordinateNickNames;
  private final boolean includeLeader;

  public FieldMaskStrategy(Set<String> allowed, Object maskValue) {
    this(allowed, maskValue, null, null, null, null, null, null, false);
  }

  public FieldMaskStrategy(
      Set<String> allowed,
      Object maskValue,
      Long currentUserId,
      String currentUserName,
      String currentNickName,
      Set<Long> subordinateUserIds,
      Set<String> subordinateUserNames,
      Set<String> subordinateNickNames,
      boolean includeLeader) {
    this.allowed = allowed;
    this.maskValue = maskValue;
    this.currentUserId = currentUserId;
    this.currentUserName = currentUserName;
    this.currentNickName = currentNickName;
    this.subordinateUserIds = subordinateUserIds;
    this.subordinateUserNames = subordinateUserNames;
    this.subordinateNickNames = subordinateNickNames;
    this.includeLeader = includeLeader;
  }

  @Override
  public void process(Field field, Object target, Set<Object> visited) {
    try {
      field.setAccessible(true);
      Object value = field.get(target);
      if (value == null) return;

      if (Modifier.isStatic(field.getModifiers()) && Modifier.isFinal(field.getModifiers())) {
        return;
      }

      if (hasOwnerPermission(target)) {
        return;
      }

      String fieldName = resolveFieldName(field);
      if (!allowed.contains(fieldName)) {
        if (value instanceof String) {
          field.set(target, maskValue);
        } else {
          field.set(target, null);
        }
      }
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }

  private String resolveFieldName(Field field) {
    FieldPermission ann = field.getAnnotation(FieldPermission.class);
    return ann != null && !ann.value().isEmpty() ? ann.value() : field.getName();
  }

  private boolean hasOwnerPermission(Object target) {
    if (target == null) {
      return false;
    }
    for (Field declaredField : getAllFields(target.getClass())) {
      OwnerUser ownerUser = declaredField.getAnnotation(OwnerUser.class);
      if (ownerUser == null) {
        continue;
      }
      try {
        declaredField.setAccessible(true);
        Object ownerValue = declaredField.get(target);
        if (hasOwnerPermissionByPriority(ownerValue)) {
          return true;
        }
      } catch (IllegalAccessException e) {
        throw new RuntimeException(e);
      }
    }
    return false;
  }

  private Long resolveOwnerUserId(Object ownerValue) {
    if (ownerValue == null) {
      return null;
    }
    if (ownerValue instanceof Long value) {
      return value;
    }
    if (ownerValue instanceof Number number) {
      return number.longValue();
    }
    if (ownerValue instanceof String str && StringUtils.isNotBlank(str)) {
      try {
        return Long.parseLong(str.trim());
      } catch (NumberFormatException ignored) {
        return null;
      }
    }
    return null;
  }

  private boolean hasOwnerPermissionByPriority(Object ownerValue) {
    Long ownerId = resolveOwnerUserId(ownerValue);
    if (ownerId != null) {
      return matchOwnerByUserId(ownerId);
    }
    if (!(ownerValue instanceof String ownerStr) || StringUtils.isBlank(ownerStr)) {
      return false;
    }
    if (matchOwnerByUserName(ownerStr)) {
      return true;
    }
    return matchOwnerByNickName(ownerStr);
  }

  private boolean matchOwnerByUserId(Long ownerId) {
    if (ownerId == null || currentUserId == null) {
      return false;
    }
    if (ownerId.equals(currentUserId)) {
      return true;
    }
    return includeLeader
        && subordinateUserIds != null
        && !subordinateUserIds.isEmpty()
        && subordinateUserIds.contains(ownerId);
  }

  private boolean matchOwnerByUserName(Object ownerValue) {
    if (!(ownerValue instanceof String ownerStr) || StringUtils.isBlank(ownerStr)) {
      return false;
    }
    if (StringUtils.isNotBlank(currentUserName) && StringUtils.equals(ownerStr, currentUserName)) {
      return true;
    }
    return includeLeader
        && subordinateUserNames != null
        && !subordinateUserNames.isEmpty()
        && subordinateUserNames.contains(ownerStr);
  }

  private boolean matchOwnerByNickName(Object ownerValue) {
    if (!(ownerValue instanceof String ownerStr) || StringUtils.isBlank(ownerStr)) {
      return false;
    }
    if (StringUtils.isNotBlank(currentNickName) && StringUtils.equals(ownerStr, currentNickName)) {
      return true;
    }
    return includeLeader
        && subordinateNickNames != null
        && !subordinateNickNames.isEmpty()
        && subordinateNickNames.contains(ownerStr);
  }

  private static Set<Field> getAllFields(Class<?> type) {
    Set<Field> fields = new java.util.LinkedHashSet<>();
    Class<?> current = type;
    while (current != null && current != Object.class) {
      Field[] declaredFields = current.getDeclaredFields();
      if (declaredFields.length > 0) {
        java.util.Collections.addAll(fields, declaredFields);
      }
      current = current.getSuperclass();
    }
    return fields;
  }
}

