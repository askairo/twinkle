package com.twinkle.mcp.appservice.system;

import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.system.service.ISysDeptService;
import com.twinkle.system.service.ISysRoleService;
import com.twinkle.system.service.ISysUserService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** MCP system directory app service: read-only user/dept/role queries. */
@Service
public class SystemDirectoryMcpAppService {
  private final ISysUserService userService;
  private final ISysDeptService deptService;
  private final ISysRoleService roleService;

  public SystemDirectoryMcpAppService(
      ISysUserService userService, ISysDeptService deptService, ISysRoleService roleService) {
    this.userService = userService;
    this.deptService = deptService;
    this.roleService = roleService;
  }

  public List<UserDirectoryItem> searchUsers(Long userId, String userName, String nickName, Long deptId) {
    SysUser query = new SysUser();
    query.setUserId(userId);
    query.setDeptId(deptId);
    query.setUserName(StringUtils.hasText(userName) ? userName.trim() : null);
    query.setNickName(StringUtils.hasText(nickName) ? nickName.trim() : null);
    return userService.selectUserList(query).stream()
        .map(
            u ->
                new UserDirectoryItem(
                    u.getUserId(), u.getUserName(), u.getNickName(), u.getDeptId(), u.getStatus()))
        .toList();
  }

  public List<DepartmentDirectoryItem> listDepartments(String keyword, Long parentId) {
    SysDept query = new SysDept();
    query.setDeptName(StringUtils.hasText(keyword) ? keyword.trim() : null);
    query.setParentId(parentId);
    return deptService.selectDeptList(query).stream()
        .map(
            d ->
                new DepartmentDirectoryItem(
                    d.getDeptId(), d.getParentId(), d.getDeptName(), d.getLeader(), d.getStatus()))
        .toList();
  }

  public List<RoleDirectoryItem> listRoles(String roleName, String roleKey) {
    SysRole query = new SysRole();
    query.setRoleName(StringUtils.hasText(roleName) ? roleName.trim() : null);
    query.setRoleKey(StringUtils.hasText(roleKey) ? roleKey.trim() : null);
    return roleService.selectRoleList(query).stream()
        .map(r -> new RoleDirectoryItem(r.getRoleId(), r.getRoleName(), r.getRoleKey(), r.getStatus()))
        .toList();
  }

  public record UserDirectoryItem(
      Long userId, String userName, String nickName, Long deptId, String status) {}

  public record DepartmentDirectoryItem(
      Long deptId, Long parentId, String deptName, String leader, String status) {}

  public record RoleDirectoryItem(Long roleId, String roleName, String roleKey, String status) {}
}
