package com.twinkle.common.datascope;

import com.twinkle.common.core.domain.entity.SysUser;
import org.aspectj.lang.JoinPoint;

/** 数据权限扩展点。店铺/仓库/供应商等行业过滤由消费方自行注册；主站脚手架不内置 WMS/SRM。 */
public interface DataScopeExtension {

  /**
   * @param joinPoint 切点（首参通常为查询对象）
   * @param user 当前登录用户实体
   * @param context 注解侧扩展参数（别名等）
   */
  void contribute(JoinPoint joinPoint, SysUser user, DataScopeExtensionContext context);
}
