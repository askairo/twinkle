package com.twinkle.framework.aspectj;

import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.utils.ConfigUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.field.FieldMaskProcessor;
import com.twinkle.system.service.ISysConfigService;
import java.util.Collections;
import java.util.Set;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 描述: 字段权限控制切面
 *
 * <p>创建日期: 2025/05/23
 *
 * @author dingsheng
 */
@Aspect
@Component
public class FieldPermissionAspect {

  private static final String FIELD_PERMISSION_LEADER_VISIBLE = "fieldPermissionLeaderVisible";
  @Autowired private ISysConfigService configService;

  @Around("@annotation(com.twinkle.common.annotation.field.EnableFieldPermission)")
  public Object handleFieldPermission(ProceedingJoinPoint joinPoint) throws Throwable {
    Object result = joinPoint.proceed(); // 执行原始方法
    if (SecurityUtils.isAdmin()) {
      return result;
    }

    // 获取字段权限集合
    Set<String> allowedColumns = SecurityUtils.getColumnPermissions(); // 应已返回 Set

    LoginUser loginUser = SecurityUtils.getLoginUser();
    SysUser user = loginUser.getUser();
    Long currentUserId = loginUser.getUserId();
    String currentUserName = loginUser.getUsername();
    String currentNickName = user == null ? null : user.getNickName();
    boolean includeLeader = includeLeaderOwnerPermission();
    Set<Long> subordinateUserIds = Collections.emptySet();
    Set<String> subordinateUserNames = Collections.emptySet();
    Set<String> subordinateNickNames = Collections.emptySet();
    if (includeLeader) {
      subordinateUserIds = emptyIfNull(loginUser.getSubordinateUserIds());
      subordinateUserNames = emptyIfNull(loginUser.getSubordinateUserNames());
      subordinateNickNames = emptyIfNull(loginUser.getSubordinateNickNames());
    }

    // 调用通用工具类处理 VO
    FieldMaskProcessor.maskFields(
        result,
        allowedColumns,
        ConfigUtils.getConfigCache(CacheConstants.MASK),
        currentUserId,
        currentUserName,
        currentNickName,
        subordinateUserIds,
        subordinateUserNames,
        subordinateNickNames,
        includeLeader);

    return result;
  }

  private <T> Set<T> emptyIfNull(Set<T> value) {
    return value == null ? Collections.emptySet() : value;
  }

  private boolean includeLeaderOwnerPermission() {
    String configValue = ConfigUtils.getConfigCache(FIELD_PERMISSION_LEADER_VISIBLE);
    if (StringUtils.isBlank(configValue)) {
      configValue = configService.selectConfigByKey(FIELD_PERMISSION_LEADER_VISIBLE);
    }
    return StringUtils.equalsIgnoreCase(StringUtils.trim(configValue), "true");
  }
}

