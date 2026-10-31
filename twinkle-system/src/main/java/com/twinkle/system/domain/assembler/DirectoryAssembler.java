package com.twinkle.system.domain.assembler;

import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.system.domain.vo.DirectoryViews.*;
import java.util.List;

/** 系统实体到最小目录视图的白名单转换。 */
public final class DirectoryAssembler {
  /** 禁止实例化静态转换器。 */
  private DirectoryAssembler() {}

  /**
   * @param values 已授权用户实体
   * @return 用户目录白名单集合
   */
  public static List<UserItem> users(List<SysUser> values) {
    return values.stream().map(DirectoryAssembler::user).toList();
  }

  /**
   * @param values 已授权部门实体
   * @return 部门目录集合
   */
  public static List<DepartmentItem> departments(List<SysDept> values) {
    return values.stream().map(DirectoryAssembler::department).toList();
  }

  /**
   * @param values 已授权角色实体
   * @return 角色目录白名单集合
   */
  public static List<RoleItem> roles(List<SysRole> values) {
    return values.stream().map(DirectoryAssembler::role).toList();
  }

  /**
   * @param user 已授权实体
   * @return 无敏感字段的用户目录项
   */
  public static UserItem user(SysUser user) {
    return new UserItem(
        user.getUserId(),
        user.getUserName(),
        user.getNickName(),
        user.getDeptId(),
        user.getStatus());
  }

  /**
   * @param dept 已授权实体
   * @return 部门目录项
   */
  public static DepartmentItem department(SysDept dept) {
    return new DepartmentItem(
        dept.getDeptId(),
        dept.getParentId(),
        dept.getDeptName(),
        dept.getLeader(),
        dept.getStatus());
  }

  /**
   * @param role 已授权实体
   * @return 不含权限集合的角色目录项
   */
  public static RoleItem role(SysRole role) {
    return new RoleItem(role.getRoleId(), role.getRoleName(), role.getRoleKey(), role.getStatus());
  }
}
