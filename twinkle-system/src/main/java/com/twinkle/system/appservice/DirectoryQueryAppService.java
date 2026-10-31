package com.twinkle.system.appservice;

import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.domain.assembler.DirectoryAssembler;
import com.twinkle.system.domain.vo.DirectoryViews.*;
import com.twinkle.system.service.ISysDeptService;
import com.twinkle.system.service.ISysRoleService;
import com.twinkle.system.service.ISysUserService;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 受现有菜单权限和Service数据范围约束的有界只读目录公共入口。 */
@Service
@Transactional(readOnly = true)
public class DirectoryQueryAppService {
  private final ISysUserService users;
  private final ISysDeptService departments;
  private final ISysRoleService roles;

  /**
   * @param users 本模块用户服务
   * @param departments 本模块部门服务
   * @param roles 本模块角色服务
   */
  public DirectoryQueryAppService(
      ISysUserService users, ISysDeptService departments, ISysRoleService roles) {
    this.users = users;
    this.departments = departments;
    this.roles = roles;
  }

  /**
   * @param userId 可选精确ID
   * @param userName 可选账号关键词
   * @param nickName 可选昵称关键词
   * @param deptId 可选部门ID
   * @return 既有数据范围内前100个用户，不包含敏感字段
   */
  public List<UserItem> searchUsers(Long userId, String userName, String nickName, Long deptId) {
    requirePermission("system:user:list");
    var query = new SysUser();
    query.setUserId(userId);
    query.setDeptId(deptId);
    query.setUserName(keyword(userName));
    query.setNickName(keyword(nickName));
    PageHelper.startPage(1, 100, false);
    try {
      return DirectoryAssembler.users(users.selectUserList(query));
    } finally {
      PageHelper.clearPage();
    }
  }

  /**
   * @param keyword 可选部门名称关键词
   * @param parentId 可选父部门ID
   * @return 既有数据范围内前100个部门，不保证完整树
   */
  public List<DepartmentItem> listDepartments(String keyword, Long parentId) {
    requirePermission("system:dept:list");
    var query = new SysDept();
    query.setDeptName(keyword(keyword));
    query.setParentId(parentId);
    PageHelper.startPage(1, 100, false);
    try {
      return DirectoryAssembler.departments(departments.selectDeptList(query));
    } finally {
      PageHelper.clearPage();
    }
  }

  /**
   * @param roleName 可选角色名称关键词
   * @param roleKey 可选角色标识
   * @return 既有数据范围内前100个角色，不包含权限集合
   */
  public List<RoleItem> listRoles(String roleName, String roleKey) {
    requirePermission("system:role:list");
    var query = new SysRole();
    query.setRoleName(keyword(roleName));
    query.setRoleKey(keyword(roleKey));
    PageHelper.startPage(1, 100, false);
    try {
      return DirectoryAssembler.roles(roles.selectRoleList(query));
    } finally {
      PageHelper.clearPage();
    }
  }

  /**
   * @param permission 现有菜单权限，不额外给MCP用户授权
   */
  private void requirePermission(String permission) {
    var caller = SecurityUtils.requireLoginUser();
    if (caller.getPermissions() == null
        || !SecurityUtils.hasPermi(caller.getPermissions(), permission)) {
      throw new AccessDeniedException("没有目录查询权限");
    }
  }

  /**
   * @param value 可选外部关键词
   * @return 规范化关键词；最长64字符，空白视为未指定
   */
  private String keyword(String value) {
    if (value == null || value.isBlank()) return null;
    String trimmed = value.trim();
    if (trimmed.length() > 64) throw new IllegalArgumentException("目录查询关键词不得超过64个字符");
    return trimmed;
  }
}
