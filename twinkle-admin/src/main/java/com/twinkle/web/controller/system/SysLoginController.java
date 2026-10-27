package com.twinkle.web.controller.system;

import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.common.core.domain.dto.SysPostDTO;
import com.twinkle.common.core.domain.entity.SysMenu;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginBody;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.framework.web.service.SysPermissionService;
import com.twinkle.system.service.ISysMenuService;
import com.twinkle.web.controller.appService.SysLoginAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录验证
 *
 * @author twinkle
 */
@Tag(name = "登录")
@RestController
public class SysLoginController {
  @Autowired private SysLoginAppService loginAppService;

  @Autowired(required = false) private com.twinkle.workbench.appservice.PersonalWorkbenchAppService personalWorkbench;

  @Autowired private ISysMenuService menuService;

  @Autowired private SysPermissionService permissionService;

  /**
   * 登录方法
   *
   * @param loginBody 登录信息
   * @return 结果
   */
  @Operation(summary = "登录")
  @PostMapping("/login")
  public AjaxResult login(@RequestBody LoginBody loginBody) {
    return loginAppService.login(loginBody);
  }


  /**
   * 获取用户信息
   *
   * @return 用户信息
   */
  @GetMapping("getInfo")
  public AjaxResult getInfo() {
    SysUser user = SecurityUtils.getLoginUser().getUser();
    // 角色集合
    Set<String> roles = permissionService.getRolePermission(user);
    // 权限集合
    Set<String> permissions = permissionService.getMenuPermission(user);
    // 岗位集合
    Set<String> posts =
        Optional.ofNullable(user.getPosts())
            .map(sysPostDTOS -> sysPostDTOS.stream().map(SysPostDTO::getPostName).collect(Collectors.toSet()))
            .orElseGet(HashSet::new);

    AjaxResult ajax = AjaxResult.success();
    ajax.put("user", user);
    ajax.put("roles", roles);
    ajax.put("posts", posts);
    ajax.put("permissions", permissions);
    ajax.put("platformStores", user.getPlatformStoreIds());
    ajax.put("columnPermissions", user.getColumnPermissions());
    // Additive feature discovery: old servers lack this field and must keep their existing homepage.
    if (personalWorkbench != null) ajax.put("personalWorkbench", personalWorkbench.capabilities());
    return ajax;
  }

  /**
   * 获取路由信息
   *
   * @return 路由信息
   */
  @GetMapping("getRouters")
  public AjaxResult getRouters() {
    Long userId = SecurityUtils.getUserId();
    List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
    return AjaxResult.success(menuService.buildMenus(menus));
  }
}

