package com.twinkle.framework.aspectj;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.twinkle.common.annotation.FeatureScope;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.utils.SecurityUtils;
import java.util.Set;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 功能权限过滤处理
 *
 * @author dingsheng
 * @date 2024/07/26
 */
@Aspect
@Component
public class FeatureScopeAspect {

  @Around("@annotation(controllerFeatureScope)")
  public Object doAround(ProceedingJoinPoint joinPoint, FeatureScope controllerFeatureScope)
      throws Throwable {
    return handleFeatureScope(joinPoint, controllerFeatureScope);
  }

  protected Object handleFeatureScope(
      final ProceedingJoinPoint joinPoint, FeatureScope controllerFeatureScope) throws Throwable {
    LoginUser loginUser;
    try {
      loginUser = SecurityUtils.getLoginUser();
    } catch (Exception e) {
      // 非登录状态 不控制权限
      return joinPoint.proceed();
    }

    SysUser sysUser = loginUser.getUser();
    Assert.notNull(sysUser, "获取当前登录用户失败");
    // 注解中的权限标识为空、管理员账户 不控制权限
    String permission = controllerFeatureScope.permission();
    if (StrUtil.isBlank(permission) || sysUser.isAdmin()) {
      return joinPoint.proceed();
    }

    Set<String> permissions = loginUser.getPermissions();

    // 判断permissions是否包含注解中的权限标识
    if (CollectionUtil.isNotEmpty(permissions)
        && permissions.stream().anyMatch(str -> str.contains(permission))) {
      return joinPoint.proceed();
    }

    return null;
  }
}

