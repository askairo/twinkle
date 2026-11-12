package com.twinkle.framework.aspectj;

import cn.hutool.core.util.StrUtil;
import com.twinkle.common.annotation.DataScope;
import com.twinkle.common.core.domain.BaseEntity;
import com.twinkle.common.core.domain.DataScopeSQL;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.text.Convert;
import com.twinkle.common.datascope.DataScopeExtension;
import com.twinkle.common.datascope.DataScopeExtensionContext;
import com.twinkle.common.security.context.PermissionContextHolder;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 部门/用户数据权限过滤。店铺/仓库/供应商等行业过滤不内置，经 {@link DataScopeExtension} 扩展。
 *
 * @author twinkle
 */
@Aspect
@Component
public class DataScopeAspect {
  /** 全部数据权限 */
  public static final String DATA_SCOPE_ALL = "1";

  /** 自定数据权限 */
  public static final String DATA_SCOPE_CUSTOM = "2";

  /** 部门数据权限 */
  public static final String DATA_SCOPE_DEPT = "3";

  /** 部门及以下数据权限 */
  public static final String DATA_SCOPE_DEPT_AND_CHILD = "4";

  /** 仅本人数据权限 */
  public static final String DATA_SCOPE_SELF = "5";

  /** 数据权限过滤关键字 */
  public static final String DATA_SCOPE = "dataScope";

  @Autowired(required = false)
  private List<DataScopeExtension> extensions = List.of();

  /**
   * @param point 切点
   * @param controllerDataScope 注解
   */
  @Before("@annotation(controllerDataScope)")
  public void doBefore(JoinPoint point, DataScope controllerDataScope) throws Throwable {
    clearDataScope(point);
    handleDataScope(point, controllerDataScope);
  }

  /**
   * @param joinPoint 切点
   * @param controllerDataScope 注解
   */
  protected void handleDataScope(final JoinPoint joinPoint, DataScope controllerDataScope) {
    LoginUser loginUser = SecurityUtils.getLoginUser();
    if (StringUtils.isNotNull(loginUser)) {
      SysUser currentUser = loginUser.getUser();
      if (StringUtils.isNotNull(currentUser) && !currentUser.isAdmin()) {
        String permission =
            StringUtils.defaultIfEmpty(
                controllerDataScope.permission(), PermissionContextHolder.getContext());
        dataScopeFilter(
            joinPoint,
            currentUser,
            controllerDataScope.deptAlias(),
            controllerDataScope.userAlias(),
            permission);
        DataScopeExtensionContext context =
            new DataScopeExtensionContext(
                permission, controllerDataScope.deptAlias(), controllerDataScope.userAlias());
        for (DataScopeExtension extension : extensions) {
          extension.contribute(joinPoint, currentUser, context);
        }
      }
    }
  }

  /**
   * 数据范围过滤
   *
   * @param joinPoint 切点
   * @param user 用户
   * @param deptAlias 部门别名
   * @param userAlias 用户别名
   * @param permission 权限字符
   */
  public static void dataScopeFilter(
      JoinPoint joinPoint, SysUser user, String deptAlias, String userAlias, String permission) {
    if (StrUtil.isBlank(deptAlias) || StrUtil.isBlank(userAlias)) {
      return;
    }

    StringBuilder sqlString = new StringBuilder();
    List<String> conditions = new ArrayList<String>();
    List<String> scopeCustomIds = new ArrayList<String>();
    user.getRoles()
        .forEach(
            role -> {
              if (DATA_SCOPE_CUSTOM.equals(role.getDataScope())
                  && StringUtils.containsAny(
                      role.getPermissions(), Convert.toStrArray(permission))) {
                scopeCustomIds.add(Convert.toStr(role.getRoleId()));
              }
            });

    for (SysRole role : user.getRoles()) {
      String dataScope = role.getDataScope();
      if (conditions.contains(dataScope)) {
        continue;
      }
      if (DATA_SCOPE_ALL.equals(dataScope)) {
        sqlString = new StringBuilder();
        conditions.add(dataScope);
        break;
      } else if (DATA_SCOPE_CUSTOM.equals(dataScope)) {
        if (scopeCustomIds.size() > 1) {
          sqlString.append(
              StringUtils.format(
                  " OR {}.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE "
                      + "role_id in ({}) ) ",
                  deptAlias,
                  String.join(",", scopeCustomIds)));
        } else {
          sqlString.append(
              StringUtils.format(
                  " OR {}.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE "
                      + "role_id = {} ) ",
                  deptAlias,
                  role.getRoleId()));
        }
      } else if (DATA_SCOPE_DEPT.equals(dataScope)) {
        sqlString.append(StringUtils.format(" OR {}.dept_id = {} ", deptAlias, user.getDeptId()));
      } else if (DATA_SCOPE_DEPT_AND_CHILD.equals(dataScope)) {
        sqlString.append(
            StringUtils.format(
                " OR {}.dept_id IN ( SELECT dept_id FROM sys_dept WHERE dept_id ="
                    + " {} or find_in_set( {} , ancestors ) )",
                deptAlias,
                user.getDeptId(),
                user.getDeptId()));
      } else if (DATA_SCOPE_SELF.equals(dataScope)) {
        if (StringUtils.isNotBlank(userAlias)) {
          sqlString.append(StringUtils.format(" OR {}.user_id = {} ", userAlias, user.getUserId()));
        } else {
          sqlString.append(StringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
        }
      }
      conditions.add(dataScope);
    }

    if (StringUtils.isEmpty(conditions)) {
      sqlString.append(StringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
    }

    if (StringUtils.isNotBlank(sqlString.toString())) {
      appendDataScopeSql(joinPoint, " AND (" + sqlString.substring(4) + ")");
    }
  }

  /**
   * 扩展方可追加额外 dataScope SQL 片段。
   *
   * @param joinPoint 切点
   * @param sqlFragment 以 AND 开头的片段
   */
  public static void appendDataScopeSql(JoinPoint joinPoint, String sqlFragment) {
    if (StringUtils.isBlank(sqlFragment)) {
      return;
    }
    Object params = joinPoint.getArgs()[0];
    if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
      BaseEntity baseEntity = (BaseEntity) params;
      Map<String, Object> map = baseEntity.getParams();
      String oldSql =
          Optional.ofNullable(map.get(DATA_SCOPE)).map(Object::toString).orElse(StrUtil.EMPTY);
      map.put(DATA_SCOPE, oldSql + sqlFragment);
    } else if (StringUtils.isNotNull(params) && params instanceof DataScopeSQL) {
      DataScopeSQL dataScopeSQL = (DataScopeSQL) params;
      dataScopeSQL.put(DATA_SCOPE, sqlFragment);
    }
  }

  /** 拼接权限sql前先清空params.dataScope参数防止注入 */
  private void clearDataScope(final JoinPoint joinPoint) {
    Object params = joinPoint.getArgs()[0];
    if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
      BaseEntity baseEntity = (BaseEntity) params;
      baseEntity.getParams().put(DATA_SCOPE, "");
    }
  }
}
