package com.twinkle.framework.aspectj;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.twinkle.common.core.domain.DataScopeSQL;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import com.twinkle.common.annotation.DataScope;
import com.twinkle.common.core.domain.BaseEntity;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.text.Convert;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.security.context.PermissionContextHolder;

/**
 * 数据过滤处理
 *
 * @author twinkle
 */
@Aspect
@Component
public class DataScopeAspect {
    /**
     * 全部数据权限
     */
    public static final String DATA_SCOPE_ALL = "1";

    /**
     * 自定数据权限
     */
    public static final String DATA_SCOPE_CUSTOM = "2";

    /**
     * 部门数据权限
     */
    public static final String DATA_SCOPE_DEPT = "3";

    /**
     * 部门及以下数据权限
     */
    public static final String DATA_SCOPE_DEPT_AND_CHILD = "4";

    /**
     * 仅本人数据权限
     */
    public static final String DATA_SCOPE_SELF = "5";

    /**
     * 数据权限过滤关键字
     */
    public static final String DATA_SCOPE = "dataScope";

    @Before("@annotation(controllerDataScope)")
    public void doBefore(JoinPoint point, DataScope controllerDataScope) throws Throwable {
        clearDataScope(point);
        handleDataScope(point, controllerDataScope);
    }

    protected void handleDataScope(final JoinPoint joinPoint, DataScope controllerDataScope) {
        // 获取当前的用户
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (StringUtils.isNotNull(loginUser)) {
            SysUser currentUser = loginUser.getUser();
            // 如果是超级管理员，则不过滤数据
            if (StringUtils.isNotNull(currentUser) && !currentUser.isAdmin()) {
                String permission = StringUtils.defaultIfEmpty(controllerDataScope.permission(),
                        PermissionContextHolder.getContext());
                // 数据权限
                dataScopeFilter(joinPoint, currentUser, controllerDataScope.deptAlias(),
                        controllerDataScope.userAlias(), permission);
                // 平台店铺权限
                platformStoreFilter(joinPoint, currentUser, controllerDataScope.platformStoreAlias());
                // 仓库权限
                warehouseUserFilter(joinPoint, currentUser, controllerDataScope.warehouseUserAlias());
                //合作伙伴权限
                supplierCodeFilter(joinPoint, currentUser, controllerDataScope.supplierCodeAlias());
            }
        }
    }

    /**
     * 数据范围过滤
     *
     * @param joinPoint  切点
     * @param user       用户
     * @param deptAlias  部门别名
     * @param userAlias  用户别名
     * @param permission 权限字符
     */
    public static void dataScopeFilter(JoinPoint joinPoint, SysUser user, String deptAlias, String userAlias,
                                       String permission) {
        // 数据校验
        if(StrUtil.isBlank(deptAlias) || StrUtil.isBlank(userAlias)){
            return;
        }

        StringBuilder sqlString = new StringBuilder();
        List<String> conditions = new ArrayList<String>();
        List<String> scopeCustomIds = new ArrayList<String>();
        user.getRoles().forEach(role -> {
            if (DATA_SCOPE_CUSTOM.equals(role.getDataScope()) && StringUtils.containsAny(role.getPermissions(),
                    Convert.toStrArray(permission))) {
                scopeCustomIds.add(Convert.toStr(role.getRoleId()));
            }
        });

        for (SysRole role : user.getRoles()) {
            String dataScope = role.getDataScope();
            if (conditions.contains(dataScope)) {
                continue;
            }
            /**去掉“功能权限”判断
             *if (!StringUtils.containsAny(role.getPermissions(), Convert.toStrArray(permission))) {
                continue;
            }*/
            if (DATA_SCOPE_ALL.equals(dataScope)) {
                sqlString = new StringBuilder();
                conditions.add(dataScope);
                break;
            } else if (DATA_SCOPE_CUSTOM.equals(dataScope)) {
                if (scopeCustomIds.size() > 1) {
                    // 多个自定数据权限使用in查询，避免多次拼接。
                    sqlString.append(StringUtils.format(" OR {}.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE " +
                            "role_id in ({}) ) ", deptAlias, String.join(",", scopeCustomIds)));
                } else {
                    sqlString.append(StringUtils.format(" OR {}.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE " +
                            "role_id = {} ) ", deptAlias, role.getRoleId()));
                }
            } else if (DATA_SCOPE_DEPT.equals(dataScope)) {
                sqlString.append(StringUtils.format(" OR {}.dept_id = {} ", deptAlias, user.getDeptId()));
            } else if (DATA_SCOPE_DEPT_AND_CHILD.equals(dataScope)) {
                sqlString.append(StringUtils.format(" OR {}.dept_id IN ( SELECT dept_id FROM sys_dept WHERE dept_id =" +
                        " {} or find_in_set( {} , ancestors ) )", deptAlias, user.getDeptId(), user.getDeptId()));
            } else if (DATA_SCOPE_SELF.equals(dataScope)) {
                if (StringUtils.isNotBlank(userAlias)) {
                    sqlString.append(StringUtils.format(" OR {}.user_id = {} ", userAlias, user.getUserId()));
                } else {
                    // 数据权限为仅本人且没有userAlias别名不查询任何数据
                    sqlString.append(StringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
                }
            }
            conditions.add(dataScope);
        }

        // 多角色情况下，所有角色都不包含传递过来的权限字符，这个时候sqlString也会为空，所以要限制一下,不查询任何数据
        if (StringUtils.isEmpty(conditions)) {
            sqlString.append(StringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
        }

        if (StringUtils.isNotBlank(sqlString.toString())) {
            Object params = joinPoint.getArgs()[0];
            if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
                BaseEntity baseEntity = (BaseEntity) params;
                baseEntity.getParams()
                          .put(DATA_SCOPE, " AND (" + sqlString.substring(4) + ")");

            } else if (StringUtils.isNotNull(params) && params instanceof DataScopeSQL) {
                DataScopeSQL dataScopeSQL = (DataScopeSQL) params;
                dataScopeSQL.put(DATA_SCOPE, " AND (" + sqlString.substring(4) + ")");
            }
        }
    }

    /**
     * 对平台店铺数据范围过滤
     *
     * @param joinPoint  切点
     * @param user       用户
     * @param platformStoreAlias  多平台店铺别名
     */
    public static void platformStoreFilter(JoinPoint joinPoint, SysUser user, String platformStoreAlias) {
        // 数据校验
        if (StrUtil.isBlank(platformStoreAlias)) {
            return;
        }

        // sql拼接
        StringBuilder sqlString = new StringBuilder();
        if(CollectionUtil.isEmpty(user.getPlatformStoreIds())){
            // 用户没有平台店铺权限
            sqlString.append(StringUtils.format("{} = 0 ", platformStoreAlias));
        }else{
            sqlString.append(StringUtils.format("{} IN ( SELECT platform_store_id FROM sys_user_platform_store WHERE user_id = {} )", platformStoreAlias, user.getUserId()));
        }

        // putSql
        putParams(joinPoint, sqlString);
    }

    public static void warehouseUserFilter(JoinPoint joinPoint, SysUser user, String warehouseUserAlias) {
        // 数据校验
        if (StrUtil.isBlank(warehouseUserAlias)) {
            return;
        }

        // sql拼接
        StringBuilder sqlString = new StringBuilder();
        //调拨场景
        if(warehouseUserAlias.equals("a.shipping_warehouse_code")){
            sqlString.append(StringUtils.format("(a.shipping_warehouse_code IN ( SELECT warehouse_code FROM sys_user_warehouse WHERE user_id = {} )",
                                                user.getUserId()));
            sqlString.append(StringUtils.format("or a.receiving_warehouse_code IN ( SELECT warehouse_code FROM sys_user_warehouse WHERE user_id = {} ))",
                                                user.getUserId()));
        }else {
            sqlString.append(StringUtils.format("{} IN ( SELECT warehouse_code FROM sys_user_warehouse WHERE user_id = {} )", warehouseUserAlias, user.getUserId()));
        }
        // putSql
        putParams(joinPoint, sqlString);
    }

    /**
     * 对平台店铺数据范围过滤
     *
     * @param joinPoint  切点
     * @param user       用户
     * @param supplierCodeAlias  多平台店铺别名
     */
    public static void supplierCodeFilter(JoinPoint joinPoint, SysUser user, String supplierCodeAlias) {
        // 数据校验
        if (StrUtil.isBlank(supplierCodeAlias)) {
            return;
        }
        // sql拼接
        StringBuilder sql = new StringBuilder();
        if(user.isPartner()){
            sql.append(StringUtils.format("{} IN ( SELECT value FROM sys_user_extend_property WHERE type = 'supplierCode' and user_id = {} )", supplierCodeAlias, user.getUserId()));
        }
        putParams(joinPoint, sql);
    }

    /**
     * put参数到params中
     *
     * @param joinPoint 切点
     * @param sqlString sqlString
     */
    private static void putParams(JoinPoint joinPoint, StringBuilder sqlString) {
        if (StringUtils.isNotBlank(sqlString.toString())) {
            Object params = joinPoint.getArgs()[0];
            if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
                BaseEntity baseEntity = (BaseEntity) params;
                String oldSql = Optional.ofNullable(baseEntity.getParams()
                                                              .get(DATA_SCOPE)
                                                              .toString())
                                        .orElse(StrUtil.EMPTY);
                baseEntity.getParams()
                          .put(DATA_SCOPE, String.format("%s AND %s ", oldSql, sqlString));
            } else if (StringUtils.isNotNull(params) && params instanceof DataScopeSQL) {
                DataScopeSQL dataScopeSQL = (DataScopeSQL) params;
                dataScopeSQL.put(DATA_SCOPE, String.format(" AND %s ", sqlString));
            }
        }
    }

    /**
     * 拼接权限sql前先清空params.dataScope参数防止注入
     */
    private void clearDataScope(final JoinPoint joinPoint) {
        Object params = joinPoint.getArgs()[0];
        if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
            BaseEntity baseEntity = (BaseEntity) params;
            baseEntity.getParams().put(DATA_SCOPE, "");
        }
    }
}

