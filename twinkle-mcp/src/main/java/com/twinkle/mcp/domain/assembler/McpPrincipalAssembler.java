package com.twinkle.mcp.domain.assembler;

import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import java.util.List;
import java.util.Set;

/** 跨MCP线程只复制授权/数据范围所需身份，不带口令散列、历史密码、令牌或请求对象。 */
public final class McpPrincipalAssembler {
  /** 禁止实例化。 */
  private McpPrincipalAssembler() {}

  /**
   * @param source HTTP层验证过的用户
   * @return 与缓存对象解耦、无凭据的授权快照
   */
  public static LoginUser snapshot(LoginUser source) {
    var target = new LoginUser();
    target.setUserId(source.getUserId());
    target.setDeptId(source.getDeptId());
    target.setPermissions(
        source.getPermissions() == null ? Set.of() : Set.copyOf(source.getPermissions()));
    var user = new SysUser();
    user.setUserId(source.getUserId());
    user.setDeptId(source.getDeptId());
    var original = source.getUser();
    if (original != null) {
      user.setUserName(original.getUserName());
      user.setNickName(original.getNickName());
      user.setStatus(original.getStatus());
      user.setDelFlag(original.getDelFlag());
      user.setSupplierCode(original.getSupplierCode());
      user.setPlatformStoreIds(
          original.getPlatformStoreIds() == null
              ? List.of()
              : List.copyOf(original.getPlatformStoreIds()));
      user.setRoles(
          original.getRoles() == null
              ? List.of()
              : original.getRoles().stream().map(McpPrincipalAssembler::role).toList());
      if (original.getDept() != null) {
        var dept = new SysDept();
        dept.setDeptId(original.getDept().getDeptId());
        dept.setDeptName(original.getDept().getDeptName());
        user.setDept(dept);
      }
    } else {
      user.setRoles(List.of());
      user.setPlatformStoreIds(List.of());
    }
    target.setUser(user);
    return target;
  }

  /**
   * @param source 数据范围角色
   * @return 与缓存角色解耦的授权角色
   */
  private static SysRole role(SysRole source) {
    var role = new SysRole();
    role.setRoleId(source.getRoleId());
    role.setRoleKey(source.getRoleKey());
    role.setRoleName(source.getRoleName());
    role.setDataScope(source.getDataScope());
    role.setStatus(source.getStatus());
    role.setPermissions(
        source.getPermissions() == null ? Set.of() : Set.copyOf(source.getPermissions()));
    return role;
  }
}
