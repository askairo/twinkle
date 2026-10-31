package com.twinkle.web.controller.system;

import cn.hutool.core.util.StrUtil;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.domain.TreeSelect;
import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import com.twinkle.framework.web.service.TokenService;
import com.twinkle.system.domain.vo.DeptUserTreeVO;
import com.twinkle.system.domain.vo.NewDeptUserTreeVO;
import com.twinkle.system.domain.vo.UserPlatformStoreTreeVO;
import com.twinkle.system.service.ISysDeptService;
import com.twinkle.system.service.ISysPostService;
import com.twinkle.system.service.ISysRoleService;
import com.twinkle.system.service.ISysUserService;
import com.twinkle.web.domain.assembler.SystemResponseAssembler;
import com.twinkle.web.domain.vo.UserEditorResponse;
import com.twinkle.web.domain.vo.UserRoleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户信息
 *
 * @author twinkle
 */
@Tag(name = "用户")
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController {
  @Autowired private ISysUserService userService;

  @Autowired private ISysRoleService roleService;

  @Autowired private ISysDeptService deptService;

  @Autowired private ISysPostService postService;

  @Autowired private TokenService tokenService;

  /**
   * @param user 查询条件 @return 用户行数组与原分页元数据
   */
  @Operation(summary = "列表")
  @PreAuthorize("@ss.hasPermi('system:user:list')")
  @GetMapping("/list")
  public PageResult<List<SysUser>> list(SysUser user) {
    startPage();
    List<SysUser> list = userService.selectUserList(user);
    return getDataTable(list);
  }

  @Log(title = "用户管理", businessType = BusinessType.EXPORT)
  @PreAuthorize("@ss.hasPermi('system:user:export')")
  @PostMapping("/export")
  public void export(HttpServletResponse response, SysUser user) throws IOException {
    List<SysUser> list = userService.selectUserList(user);
    for (SysUser u : list) {
      if (u.getDept() != null) {
        u.setDeptName(u.getDept().getDeptName());
        u.setDeptLeader(u.getDept().getLeader());
      }
    }
    EasyExcelUtil.export(response, "用户数据", list, SysUser.class);
  }

  /**
   * @param file 用户导入表格 @param updateSupport 是否更新已有用户 @return 导入结果消息
   */
  @Log(title = "用户管理", businessType = BusinessType.IMPORT)
  @PreAuthorize("@ss.hasPermi('system:user:import')")
  @PostMapping("/importData")
  public ApiResult<Void> importData(MultipartFile file, boolean updateSupport) throws Exception {
    List<SysUser> userList = EasyExcelUtil.importExcel(file, SysUser.class);
    String operName = getUsername();
    String message = userService.importUser(userList, updateSupport, operName);
    return ApiResult.success(message, null);
  }

  @PostMapping("/importTemplate")
  public void importTemplate(HttpServletResponse response) throws IOException {
    EasyExcelUtil.exportTemplate(response, "用户数据", SysUser.class);
  }

  /**
   * @param userId 用户ID；null为新增模式 @return 用户资料和可选角色、岗位，保持顶层字段
   */
  @PreAuthorize("@ss.hasPermi('system:user:query')")
  @GetMapping(value = {"/", "/{userId}"})
  public UserEditorResponse getInfo(@PathVariable(value = "userId", required = false) Long userId) {
    userService.checkUserDataScope(userId);
    List<SysRole> roles = roleService.selectRoleAll();
    UserEditorResponse result =
        SystemResponseAssembler.userOptions(
            SysUser.isAdmin(userId)
                ? roles
                : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()),
            postService.selectPostAll());
    if (StringUtils.isNotNull(userId)) {
      SysUser sysUser = userService.selectUserById(userId);
      SystemResponseAssembler.userDetails(
          result,
          sysUser,
          postService.selectPostListByUserId(userId),
          sysUser.getRoles().stream().map(SysRole::getRoleId).collect(Collectors.toList()));
    }
    return result;
  }

  /**
   * @param user 待新增用户资料 @return 新增结果，不返回行数载荷
   */
  @PreAuthorize("@ss.hasPermi('system:user:add')")
  @Log(title = "用户管理", businessType = BusinessType.INSERT)
  @PostMapping
  public ApiResult<Void> add(@Validated @RequestBody SysUser user) {
    deptService.checkDeptDataScope(user.getDeptId());
    roleService.checkRoleDataScope(user.getRoleIds());
    if (!userService.checkUserNameUnique(user)) {
      return ApiResult.error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
    } else if (StringUtils.isNotEmpty(user.getPhonenumber())
        && !userService.checkPhoneUnique(user)) {
      return ApiResult.error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
    } else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user)) {
      return ApiResult.error("新增用户'" + user.getUserName() + "'失败，邮箱账号已存在");
    }
    user.setCreateBy(getUsername());
    user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
    return ApiResult.fromRows(userService.insertUser(user));
  }

  /**
   * 修改基本资料，密码只允许通过独立重置接口更改。
   *
   * @param user 用户资料
   * @return 修改结果
   */
  @PreAuthorize("@ss.hasPermi('system:user:edit')")
  @Log(title = "用户管理", businessType = BusinessType.UPDATE)
  @PutMapping
  public ApiResult<Void> edit(@Validated @RequestBody SysUser user) {
    userService.checkUserAllowed(user);
    userService.checkUserDataScope(user.getUserId());
    deptService.checkDeptDataScope(user.getDeptId());
    roleService.checkRoleDataScope(user.getRoleIds());
    if (!userService.checkUserNameUnique(user)) {
      return ApiResult.error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
    } else if (StringUtils.isNotEmpty(user.getPhonenumber())
        && !userService.checkPhoneUnique(user)) {
      return ApiResult.error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
    } else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user)) {
      return ApiResult.error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
    }
    user.setPassword(null);
    user.setHistoryPwd(null);
    user.setUpdateBy(getUsername());
    return ApiResult.fromRows(userService.updateUser(user));
  }

  /**
   * @param userIds 待删除用户ID @return 删除结果，保留禁止删除本人的规则
   */
  @PreAuthorize("@ss.hasPermi('system:user:remove')")
  @Log(title = "用户管理", businessType = BusinessType.DELETE)
  @DeleteMapping("/{userIds}")
  public ApiResult<Void> remove(@PathVariable Long[] userIds) {
    if (ArrayUtils.contains(userIds, getUserId())) {
      return ApiResult.error("当前用户不能删除");
    }
    return ApiResult.fromRows(userService.deleteUserByIds(userIds));
  }

  /**
   * @param user 待重置账号与新密码 @return 重置结果，不返回凭据
   */
  @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
  @Log(title = "用户管理", businessType = BusinessType.UPDATE)
  @PutMapping("/resetPwd")
  public ApiResult<Void> resetPwd(@RequestBody SysUser user) {
    userService.checkUserAllowed(user);
    userService.checkUserDataScope(user.getUserId());
    user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
    user.setUpdateBy(getUsername());
    user.setPwdTime(new Date());
    userService.resetPwd(user);
    tokenService.delLoginUser(user.getUserId());
    return ApiResult.success();
  }

  /**
   * @param user 目标用户与状态 @return 状态修改结果
   */
  @PreAuthorize("@ss.hasPermi('system:user:edit')")
  @Log(title = "用户管理", businessType = BusinessType.UPDATE)
  @PutMapping("/changeStatus")
  public ApiResult<Void> changeStatus(@RequestBody SysUser user) {
    userService.checkUserAllowed(user);
    userService.checkUserDataScope(user.getUserId());
    user.setUpdateBy(getUsername());
    userService.updateUserStatus(user);
    if (StrUtil.equals(user.getStatus(), "1")) {
      tokenService.delLoginUser(user.getUserId());
    }
    return ApiResult.success();
  }

  /**
   * @param userId 目标用户ID @return 用户与既有规则过滤的角色选项
   */
  @PreAuthorize("@ss.hasPermi('system:user:query')")
  @GetMapping("/authRole/{userId}")
  public UserRoleResponse authRole(@PathVariable("userId") Long userId) {
    SysUser user = userService.selectUserById(userId);
    List<SysRole> roles = roleService.selectRolesByUserId(userId);
    return SystemResponseAssembler.userRoles(
        user,
        SysUser.isAdmin(userId)
            ? roles
            : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
  }

  /**
   * @param userId 目标用户ID @param roleIds 已校验角色ID @return 授权操作结果
   */
  @PreAuthorize("@ss.hasPermi('system:user:edit')")
  @Log(title = "用户管理", businessType = BusinessType.GRANT)
  @PutMapping("/authRole")
  public ApiResult<Void> insertAuthRole(Long userId, Long[] roleIds) {
    userService.checkUserDataScope(userId);
    roleService.checkRoleDataScope(roleIds);
    userService.insertUserAuth(userId, roleIds);
    return ApiResult.success();
  }

  /**
   * @param dept 现有部门查询条件 @return 现有数据范围内的部门树
   */
  @PreAuthorize("@ss.hasPermi('system:user:list')")
  @GetMapping("/deptTree")
  public ApiResult<List<TreeSelect>> deptTree(SysDept dept) {
    return ApiResult.success(deptService.selectDeptTreeList(dept));
  }

  @Operation(summary = "部门用户树")
  @GetMapping("/tree")
  public PageResult<List<DeptUserTreeVO>> userTree() {
    List<DeptUserTreeVO> list = userService.userTree();
    return getDataTable(list);
  }

  @Operation(summary = "部门用户树-新")
  @GetMapping("/newTree")
  public PageResult<List<NewDeptUserTreeVO>> newUserTree(
      @RequestParam(value = "isLeaving") Boolean isLeaving) {
    List<NewDeptUserTreeVO> list = userService.newUserTree();
    return getDataTable(list);
  }

  @Operation(summary = "用户多平台店铺树")
  @GetMapping(value = "/platformStoreTree/{userId}")
  public ApiResult<UserPlatformStoreTreeVO> platformStoreTree(@PathVariable("userId") Long userId) {
    return ApiResult.success(userService.userPlatformStoreTree(userId));
  }

  /**
   * @param user 用户与平台店铺范围 @return 更新结果
   */
  @Operation(summary = "修改用户多平台店铺")
  @Log(title = "用户管理", businessType = BusinessType.UPDATE)
  @PutMapping("/platformStoreTree")
  public ApiResult<Void> editUserPlatformStore(@Validated @RequestBody SysUser user) {
    userService.checkUserAllowed(user);
    userService.checkUserDataScope(user.getUserId());
    return ApiResult.fromRows(userService.updateUserPlatform(user));
  }
}
