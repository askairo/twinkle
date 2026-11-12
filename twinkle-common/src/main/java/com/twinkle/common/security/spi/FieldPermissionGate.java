package com.twinkle.common.security.spi;

import java.util.Set;

/** 字段权限判定 SPI。序列化器只问门闸，不直连 SysUser/配置表实现细节。 */
public interface FieldPermissionGate {

  /**
   * @return 当前用户是否管理员
   */
  boolean isAdmin();

  /**
   * @return 当前用户列权限集合
   */
  Set<String> columnPermissions();

  /**
   * @return 掩码文案
   */
  String maskValue();

  /**
   * @return 是否允许上级查看下属字段
   */
  boolean leaderVisible();

  /**
   * @param currentObject 正在序列化的 Bean
   * @return 是否因所有者/下属关系可见
   */
  boolean hasOwnerPermission(Object currentObject);
}
