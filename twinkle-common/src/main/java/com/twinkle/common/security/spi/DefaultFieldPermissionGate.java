package com.twinkle.common.security.spi;

import com.twinkle.common.annotation.field.OwnerUser;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.utils.ConfigUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.spring.SpringUtils;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/** 主站默认字段权限门闸。序列化器只依赖 {@link FieldPermissionGate}；本实现仍使用 LoginUser / SysUser 与配置缓存。 */
@Component
@ConditionalOnMissingBean(FieldPermissionGate.class)
public class DefaultFieldPermissionGate implements FieldPermissionGate {
  private static final String FIELD_PERMISSION_LEADER_VISIBLE = "fieldPermissionLeaderVisible";
  private static final String LEGACY_FIELD_PERMISSION_MODEL = "fieldPermissionModel";

  /**
   * @return 是否管理员
   */
  @Override
  public boolean isAdmin() {
    return SecurityUtils.isAdmin();
  }

  /**
   * @return 列权限
   */
  @Override
  public Set<String> columnPermissions() {
    return SecurityUtils.getColumnPermissions();
  }

  /**
   * @return 掩码
   */
  @Override
  public String maskValue() {
    return ConfigUtils.getConfigCache(CacheConstants.MASK);
  }

  /**
   * @return 上级是否可见下属
   */
  @Override
  public boolean leaderVisible() {
    String configValue = ConfigUtils.getConfigCache(FIELD_PERMISSION_LEADER_VISIBLE);
    if (StringUtils.isBlank(configValue)) {
      configValue = ConfigUtils.getConfigCache(LEGACY_FIELD_PERMISSION_MODEL);
    }
    return StringUtils.equalsIgnoreCase(StringUtils.trim(configValue), "true");
  }

  /**
   * @param currentObject 当前 Bean
   * @return 所有者可见性
   */
  @Override
  public boolean hasOwnerPermission(Object currentObject) {
    if (currentObject == null) {
      return false;
    }
    LoginUser loginUser = SecurityUtils.getLoginUser();
    Long currentUserId = loginUser.getUserId();
    String currentUserName = loginUser.getUsername();
    SysUser user = loginUser.getUser();
    String currentNickName = user == null ? null : user.getNickName();

    boolean includeLeader = leaderVisible();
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
    for (SubordinateIdentity subordinate : queryDirectSubordinates(currentUserId)) {
      if (subordinate.userId() != null) {
        subordinateUserIds.add(subordinate.userId());
      }
      if (StringUtils.isNotBlank(subordinate.userName())) {
        subordinateUserNames.add(subordinate.userName());
      }
      if (StringUtils.isNotBlank(subordinate.nickName())) {
        subordinateNickNames.add(subordinate.nickName());
      }
    }
    loginUser.setSubordinateUserIds(subordinateUserIds);
    loginUser.setSubordinateUserNames(subordinateUserNames);
    loginUser.setSubordinateNickNames(subordinateNickNames);
  }

  private <T> Set<T> emptyIfNull(Set<T> value) {
    return value == null ? Collections.emptySet() : value;
  }

  private List<SubordinateIdentity> queryDirectSubordinates(Long currentUserId) {
    try {
      DirectSubordinateQuery query = SpringUtils.getBean(DirectSubordinateQuery.class);
      List<SubordinateIdentity> result = query.findDirectSubordinates(currentUserId);
      return result == null ? List.of() : result;
    } catch (Exception ignored) {
      return List.of();
    }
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
