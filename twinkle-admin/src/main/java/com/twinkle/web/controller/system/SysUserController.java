package com.twinkle.web.controller.system;



import java.io.IOException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import cn.hutool.core.util.StrUtil;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.framework.web.service.TokenService;
import com.twinkle.system.domain.vo.DeptUserTreeVO;
import com.twinkle.system.domain.vo.NewDeptUserTreeVO;
import com.twinkle.system.domain.vo.UserPlatformStoreTreeVO;
import com.twinkle.system.service.ISysDeptService;
import com.twinkle.system.service.ISysPostService;
import com.twinkle.system.service.ISysRoleService;
import com.twinkle.system.service.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletResponse;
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
@Tag(name ="用户")
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController {
  @Autowired private ISysUserService userService;

  @Autowired private ISysRoleService roleService;

  @Autowired private ISysDeptService deptService;

  @Autowired private ISysPostService postService;

  @Autowired private TokenService tokenService;

  /** 获取用户列表 */
@Operation(summary = "列表")
  @PreAuthorize("@ss.hasPermi('system:user:list')")
  @GetMapping("/list")
  public TableDataInfo list(SysUser user) {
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

  @Log(title = "用户管理", businessType = BusinessType.IMPORT)
  @PreAuthorize("@ss.hasPermi('system:user:import')")
  @PostMapping("/importData")
  public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
    List<SysUser> userList = EasyExcelUtil.importExcel(file, SysUser.class);
    String operName = getUsername();
    String message = userService.importUser(userList, updateSupport, operName);
    return success(message);
  }

  @PostMapping("/importTemplate")
  public void importTemplate(HttpServletResponse response) throws IOException {
    EasyExcelUtil.exportTemplate(response, "用户数据", SysUser.class);
  }

  /** 根据用户编号获取详细信息 */
  @PreAuthorize("@ss.hasPermi('system:user:query')")
  @GetMapping(value = {"/", "/{userId}"})
  public AjaxResult getInfo(@PathVariable(value = "userId", required = false) Long userId) {
    userService.checkUserDataScope(userId);
    AjaxResult ajax = AjaxResult.success();
    List<SysRole> roles = roleService.selectRoleAll();
    ajax.put(
        "roles",
        SysUser.isAdmin(userId)
            ? roles
            : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
    ajax.put("posts", postService.selectPostAll());
    if (StringUtils.isNotNull(userId)) {
      SysUser sysUser = userService.selectUserById(userId);
      ajax.put(AjaxResult.DATA_TAG, sysUser);
      ajax.put("postIds", postService.selectPostListByUserId(userId));
      ajax.put(
          "roleIds",
          sysUser.getRoles().stream().map(SysRole::getRoleId).collect(Collectors.toList()));
    }
    return ajax;
  }

  /** 新增用户 */
  @PreAuthorize("@ss.hasPermi('system:user:add')")
  @Log(title = "用户管理", businessType = BusinessType.INSERT)
  @PostMapping
  public AjaxResult add(@Validated @RequestBody SysUser user) {
    deptService.checkDeptDataScope(user.getDeptId());
    roleService.checkRoleDataScope(user.getRoleIds());
    if (!userService.checkUserNameUnique(user)) {
      return error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
    } else if (StringUtils.isNotEmpty(user.getPhonenumber())
        && !userService.checkPhoneUnique(user)) {
      return error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
    } else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user)) {
      return error("新增用户'" + user.getUserName() + "'失败，邮箱账号已存在");
    }
    user.setCreateBy(getUsername());
    user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
    return toAjax(userService.insertUser(user));
  }

  /**
   * 修改基本资料，密码只允许通过独立重置接口更改。
   * @param user 用户资料
   * @return 修改结果
   */
  @PreAuthorize("@ss.hasPermi('system:user:edit')")
  @Log(title = "用户管理", businessType = BusinessType.UPDATE)
  @PutMapping
  public AjaxResult edit(@Validated @RequestBody SysUser user) {
    userService.checkUserAllowed(user);
    userService.checkUserDataScope(user.getUserId());
    deptService.checkDeptDataScope(user.getDeptId());
    roleService.checkRoleDataScope(user.getRoleIds());
    if (!userService.checkUserNameUnique(user)) {
      return error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
    } else if (StringUtils.isNotEmpty(user.getPhonenumber())
        && !userService.checkPhoneUnique(user)) {
      return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
    } else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user)) {
      return error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
    }
    user.setPassword(null);
    user.setHistoryPwd(null);
    user.setUpdateBy(getUsername());
    return toAjax(userService.updateUser(user));
  }

  /** 删除用户 */
  @PreAuthorize("@ss.hasPermi('system:user:remove')")
  @Log(title = "用户管理", businessType = BusinessType.DELETE)
  @DeleteMapping("/{userIds}")
  public AjaxResult remove(@PathVariable Long[] userIds) {
    if (ArrayUtils.contains(userIds, getUserId())) {
      return error("当前用户不能删除");
    }
    return toAjax(userService.deleteUserByIds(userIds));
  }

  /** 重置密码 */
  @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
  @Log(title = "用户管理", businessType = BusinessType.UPDATE)
  @PutMapping("/resetPwd")
  public AjaxResult resetPwd(@RequestBody SysUser user) {
    userService.checkUserAllowed(user);
    userService.checkUserDataScope(user.getUserId());
    user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
    user.setUpdateBy(getUsername());
    user.setPwdTime(new Date());
    userService.resetPwd(user);
    tokenService.delLoginUser(user.getUserId());
    return AjaxResult.success();
  }

  /** 状态修改 */
  @PreAuthorize("@ss.hasPermi('system:user:edit')")
  @Log(title = "用户管理", businessType = BusinessType.UPDATE)
  @PutMapping("/changeStatus")
  public AjaxResult changeStatus(@RequestBody SysUser user) {
    userService.checkUserAllowed(user);
    userService.checkUserDataScope(user.getUserId());
    user.setUpdateBy(getUsername());
    userService.updateUserStatus(user);
    if (StrUtil.equals(user.getStatus(), "1")) {
      tokenService.delLoginUser(user.getUserId());
    }
    return AjaxResult.success();
  }

  /** 根据用户编号获取授权角色 */
  @PreAuthorize("@ss.hasPermi('system:user:query')")
  @GetMapping("/authRole/{userId}")
  public AjaxResult authRole(@PathVariable("userId") Long userId) {
    AjaxResult ajax = AjaxResult.success();
    SysUser user = userService.selectUserById(userId);
    List<SysRole> roles = roleService.selectRolesByUserId(userId);
    ajax.put("user", user);
    ajax.put(
        "roles",
        SysUser.isAdmin(userId)
            ? roles
            : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
    return ajax;
  }

  /** 用户授权角色 */
  @PreAuthorize("@ss.hasPermi('system:user:edit')")
  @Log(title = "用户管理", businessType = BusinessType.GRANT)
  @PutMapping("/authRole")
  public AjaxResult insertAuthRole(Long userId, Long[] roleIds) {
    userService.checkUserDataScope(userId);
    roleService.checkRoleDataScope(roleIds);
    userService.insertUserAuth(userId, roleIds);
    return success();
  }

  /** 获取部门树列表 */
  @PreAuthorize("@ss.hasPermi('system:user:list')")
  @GetMapping("/deptTree")
  public AjaxResult deptTree(SysDept dept) {
    return success(deptService.selectDeptTreeList(dept));
  }

@Operation(summary = "部门用户树")
  @GetMapping("/tree")
  public TableDataInfo<List<DeptUserTreeVO>> userTree() {
    List<DeptUserTreeVO> list = userService.userTree();
    return getDataTable(list);
  }

@Operation(summary = "部门用户树-新")
  @GetMapping("/newTree")
  public TableDataInfo<List<NewDeptUserTreeVO>> newUserTree(@RequestParam(value = "isLeaving") Boolean isLeaving) {
    List<NewDeptUserTreeVO> list = userService.newUserTree();
    return getDataTable(list);
  }

@Operation(summary = "用户多平台店铺树")
  @GetMapping(value = "/platformStoreTree/{userId}")
  public AjaxResultNew<UserPlatformStoreTreeVO> platformStoreTree(
      @PathVariable("userId") Long userId) {
    return AjaxResultNew.success(userService.userPlatformStoreTree(userId));
  }

@Operation(summary = "修改用户多平台店铺")
  @Log(title = "用户管理", businessType = BusinessType.UPDATE)
  @PutMapping("/platformStoreTree")
  public AjaxResult editUserPlatformStore(@Validated @RequestBody SysUser user) {
    userService.checkUserAllowed(user);
    userService.checkUserDataScope(user.getUserId());
    return toAjax(userService.updateUserPlatform(user));
  }
}

