package com.twinkle.common.config.serializer;

import com.twinkle.common.annotation.field.JsonFieldPermission;
import com.twinkle.common.annotation.field.OwnerUser;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.utils.ConfigUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.spring.SpringUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/**
 * 描述: 字段权限序列化器
 *
 * <p>没有对应字段权限的会被清洗为指定的掩码值
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public class FieldPermissionJsonSerializer extends ValueSerializer<Object> {

  private static final String FIELD_PERMISSION_LEADER_VISIBLE = "fieldPermissionLeaderVisible";
  private static final String LEGACY_FIELD_PERMISSION_MODEL = "fieldPermissionModel";

  private String fieldKey;

  public FieldPermissionJsonSerializer() {}

  public FieldPermissionJsonSerializer(String fieldKey) {
    this.fieldKey = fieldKey;
  }

  /**
   * Applies column permission and owner visibility before writing a field.
   *
   * @param value original field value
   * @param gen Jackson 3 output generator
   * @param serializers active serialization context
   */
  @Override
  public void serialize(Object value, JsonGenerator gen, SerializationContext serializers) {
    if (!SecurityUtils.isAdmin()
        && fieldKey != null
        && !SecurityUtils.getColumnPermissions().contains(fieldKey)
        && !hasOwnerPermission(gen.currentValue())) {
      gen.writeString(ConfigUtils.getConfigCache(CacheConstants.MASK));
    } else {
      gen.writePOJO(value); // 原样输出
    }
  }

  /**
   * Resolves the field permission key without changing the shared serializer.
   *
   * @param prov active serialization context
   * @param property annotated property, or null at the root
   * @return property-local serializer
   */
  @Override
  public ValueSerializer<?> createContextual(SerializationContext prov, BeanProperty property) {
    if (property == null) return this;
    JsonFieldPermission anno = property.getAnnotation(JsonFieldPermission.class);
    if (anno != null) {
      return new FieldPermissionJsonSerializer(anno.value());
    }
    return prov.findPrimaryPropertySerializer(property.getType(), property);
  }

  private boolean hasOwnerPermission(Object currentObject) {
    if (currentObject == null) {
      return false;
    }
    LoginUser loginUser = SecurityUtils.getLoginUser();
    Long currentUserId = loginUser.getUserId();
    String currentUserName = loginUser.getUsername();
    SysUser user = loginUser.getUser();
    String currentNickName = user == null ? null : user.getNickName();

    boolean includeLeader = includeLeaderOwnerPermission();
    Set<Long> subordinateUserIds = Collections.emptySet();
    Set<String> subordinateUserNames = Collections.emptySet();
    Set<String> subordinateNickNames = Collections.emptySet();
    if (includeLeader && currentUserId != null && currentUserId > 0) {
      fillSubordinateCache(loginUser, currentUserId);
      subordinateUserIds = emptyIfNull(loginUser.getSubordinateUserIds());
      subordinateUserNames = emptyIfNull(loginUser.getSubordinateUserNames());
      subordinateNickNames = emptyIfNull(loginUser.getSubordinateNickNames());
    }

    for (Field field : getAllFields(currentObject.getClass())) {
      if (field.getAnnotation(OwnerUser.class) == null) {
        continue;
      }
      try {
        field.setAccessible(true);
        Object ownerValue = field.get(currentObject);
        if (matchOwner(
            ownerValue,
            currentUserId,
            currentUserName,
            currentNickName,
            includeLeader,
            subordinateUserIds,
            subordinateUserNames,
            subordinateNickNames)) {
          return true;
        }
      } catch (IllegalAccessException e) {
        throw new RuntimeException(e);
      }
    }
    return false;
  }

  private void fillSubordinateCache(LoginUser loginUser, Long currentUserId) {
    if (loginUser.getSubordinateUserIds() != null
        && loginUser.getSubordinateUserNames() != null
        && loginUser.getSubordinateNickNames() != null) {
      return;
    }
    Set<Long> subordinateUserIds = new HashSet<>();
    Set<String> subordinateUserNames = new HashSet<>();
    Set<String> subordinateNickNames = new HashSet<>();
    for (SysUser subordinate : queryDirectSubordinates(currentUserId)) {
      if (subordinate.getUserId() != null) {
        subordinateUserIds.add(subordinate.getUserId());
      }
      if (StringUtils.isNotBlank(subordinate.getUserName())) {
        subordinateUserNames.add(subordinate.getUserName());
      }
      if (StringUtils.isNotBlank(subordinate.getNickName())) {
        subordinateNickNames.add(subordinate.getNickName());
      }
    }
    loginUser.setSubordinateUserIds(subordinateUserIds);
    loginUser.setSubordinateUserNames(subordinateUserNames);
    loginUser.setSubordinateNickNames(subordinateNickNames);
  }

  private <T> Set<T> emptyIfNull(Set<T> value) {
    return value == null ? Collections.emptySet() : value;
  }

  private boolean includeLeaderOwnerPermission() {
    String configValue = ConfigUtils.getConfigCache(FIELD_PERMISSION_LEADER_VISIBLE);
    if (StringUtils.isBlank(configValue)) {
      configValue = ConfigUtils.getConfigCache(LEGACY_FIELD_PERMISSION_MODEL);
    }
    return StringUtils.equalsIgnoreCase(StringUtils.trim(configValue), "true");
  }

  @SuppressWarnings("unchecked")
  private List<SysUser> queryDirectSubordinates(Long currentUserId) {
    try {
      Object userService = SpringUtils.getBean("sysUserServiceImpl");
      Method method = userService.getClass().getMethod("selectDirectSubordinates", Long.class);
      Object result = method.invoke(userService, currentUserId);
      if (result instanceof List<?> list) {
        return (List<SysUser>) list;
      }
    } catch (Exception ignored) {
      // ignore and fallback empty
    }
    return Collections.emptyList();
  }

  private boolean matchOwner(
      Object ownerValue,
      Long currentUserId,
      String currentUserName,
      String currentNickName,
      boolean includeLeader,
      Set<Long> subordinateUserIds,
      Set<String> subordinateUserNames,
      Set<String> subordinateNickNames) {
    Long ownerId = resolveOwnerUserId(ownerValue);
    if (ownerId != null) {
      if (currentUserId != null && ownerId.equals(currentUserId)) {
        return true;
      }
      return includeLeader && subordinateUserIds.contains(ownerId);
    }
    if (!(ownerValue instanceof String ownerStr) || StringUtils.isBlank(ownerStr)) {
      return false;
    }
    if (StringUtils.isNotBlank(currentUserName) && StringUtils.equals(currentUserName, ownerStr)) {
      return true;
    }
    if (includeLeader && subordinateUserNames.contains(ownerStr)) {
      return true;
    }
    if (StringUtils.isNotBlank(currentNickName) && StringUtils.equals(currentNickName, ownerStr)) {
      return true;
    }
    return includeLeader && subordinateNickNames.contains(ownerStr);
  }

  private Long resolveOwnerUserId(Object ownerValue) {
    if (ownerValue == null) {
      return null;
    }
    if (ownerValue instanceof Long longValue) {
      return longValue;
    }
    if (ownerValue instanceof Number numberValue) {
      return numberValue.longValue();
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

  private List<Field> getAllFields(Class<?> type) {
    List<Field> fields = new java.util.ArrayList<>();
    Class<?> current = type;
    while (current != null && current != Object.class) {
      Field[] declaredFields = current.getDeclaredFields();
      if (declaredFields.length > 0) {
        Collections.addAll(fields, declaredFields);
      }
      current = current.getSuperclass();
    }
    return fields;
  }
}
