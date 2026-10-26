package com.twinkle.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/** 最小只读目录视图；不返回联系方式、密码、令牌或角色权限集合。 */
public final class DirectoryViews {
  /** 禁止构造命名空间。 */
  private DirectoryViews() {}

  @Schema(description = "用户目录项")
  public record UserItem(
      @Schema(description = "用户ID") Long userId,
      @Schema(description = "账号") String userName,
      @Schema(description = "昵称") String nickName,
      @Schema(description = "部门ID") Long deptId,
      @Schema(description = "账号状态") String status) {}

  @Schema(description = "部门目录项，不保证返回完整树")
  public record DepartmentItem(
      @Schema(description = "部门ID") Long deptId,
      @Schema(description = "父部门ID") Long parentId,
      @Schema(description = "部门名称") String deptName,
      @Schema(description = "负责人") String leader,
      @Schema(description = "部门状态") String status) {}

  @Schema(description = "角色目录项")
  public record RoleItem(
      @Schema(description = "角色ID") Long roleId,
      @Schema(description = "角色名称") String roleName,
      @Schema(description = "角色标识") String roleKey,
      @Schema(description = "角色状态") String status) {}
}
