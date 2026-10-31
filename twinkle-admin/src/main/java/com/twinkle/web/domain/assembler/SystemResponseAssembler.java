package com.twinkle.web.domain.assembler;

import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.domain.TreeSelect;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.system.domain.SysPost;
import com.twinkle.web.domain.vo.RoleDeptResponse;
import com.twinkle.web.domain.vo.RoleMenuResponse;
import com.twinkle.web.domain.vo.UserEditorResponse;
import com.twinkle.web.domain.vo.UserRoleResponse;
import java.util.List;

/** 仅映射系统管理响应；角色过滤、数据范围与更新规则不进入Assembler。 */
public final class SystemResponseAssembler {
  /** 不允许实例化。 */
  private SystemResponseAssembler() {}

  /**
   * @param roles 已过滤可选角色 @param posts 可选岗位 @return 新增用户模式响应
   */
  public static UserEditorResponse userOptions(List<SysRole> roles, List<SysPost> posts) {
    var response = success(new UserEditorResponse());
    response.setRoles(roles);
    response.setPosts(posts);
    return response;
  }

  /**
   * @param response 已含选项的响应 @param user 编辑目标用户 @param postIds 已选岗位
   * @param roleIds 已选角色
   */
  public static void userDetails(
      UserEditorResponse response, SysUser user, List<Long> postIds, List<Long> roleIds) {
    response.setData(user);
    response.setPostIds(postIds);
    response.setRoleIds(roleIds);
  }

  /**
   * @param user 目标用户 @param roles 已按现有规则过滤的角色 @return 顶层user/roles响应
   */
  public static UserRoleResponse userRoles(SysUser user, List<SysRole> roles) {
    var response = success(new UserRoleResponse());
    response.setUser(user);
    response.setRoles(roles);
    return response;
  }

  /**
   * @param checked 已选菜单ID @param menus 可选菜单树 @return 顶层checkedKeys/menus响应
   */
  public static RoleMenuResponse roleMenus(List<Long> checked, List<TreeSelect> menus) {
    var response = success(new RoleMenuResponse());
    response.setCheckedKeys(checked);
    response.setMenus(menus);
    return response;
  }

  /**
   * @param checked 已选部门ID @param depts 可选部门树 @return 顶层checkedKeys/depts响应
   */
  public static RoleDeptResponse roleDepartments(List<Long> checked, List<TreeSelect> depts) {
    var response = success(new RoleDeptResponse());
    response.setCheckedKeys(checked);
    response.setDepts(depts);
    return response;
  }

  /**
   * @param response 具体端点响应 @param <R> 具体响应类型 @return 默认成功响应
   */
  private static <R extends ApiResult<?>> R success(R response) {
    response.setCode(HttpStatus.SUCCESS);
    response.setMsg("操作成功");
    return response;
  }
}
