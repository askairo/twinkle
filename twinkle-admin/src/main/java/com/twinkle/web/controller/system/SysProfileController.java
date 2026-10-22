package com.twinkle.web.controller.system;

import com.twinkle.common.annotation.Log;
import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.framework.web.service.SysLoginService;
import com.twinkle.framework.web.service.TokenService;
import com.twinkle.system.service.IFileManager;
import com.twinkle.system.service.ISysUserService;
import com.twinkle.web.controller.appService.SysLoginAppService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 个人信息 业务处理
 *
 * @author twinkle
 */
@Tag(name = "个人信息")
@RestController
@RequestMapping("/system/user/profile")
public class SysProfileController extends BaseController {
  @Autowired private ISysUserService userService;
  @Autowired private TokenService tokenService;
  @Autowired private IFileManager fileManager;
  @Autowired private SysLoginService loginService;
  @Autowired private SysLoginAppService loginAppService;

  /** 个人信息 */
  @GetMapping
  public AjaxResult profile() {
    LoginUser loginUser = getLoginUser();
    SysUser user = loginUser.getUser();
    AjaxResult ajax = AjaxResult.success(user);
    ajax.put("roleGroup", userService.selectUserRoleGroup(loginUser.getUsername()));
    ajax.put("postGroup", userService.selectUserPostGroup(loginUser.getUsername()));
    return ajax;
  }

  /** 修改用户 */
  @Log(title = "个人信息", businessType = BusinessType.UPDATE)
  @PutMapping
  public AjaxResult updateProfile(@RequestBody SysUser user) {
    LoginUser loginUser = getLoginUser();
    SysUser currentUser = loginUser.getUser();
    currentUser.setNickName(user.getNickName());
    currentUser.setEmail(user.getEmail());
    currentUser.setPhonenumber(user.getPhonenumber());
    currentUser.setSex(user.getSex());
    if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(currentUser)) {
      return error("修改用户'" + loginUser.getUsername() + "'失败，手机号码已存在");
    }
    if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(currentUser)) {
      return error("修改用户'" + loginUser.getUsername() + "'失败，邮箱账号已存在");
    }
    if (userService.updateUserProfile(currentUser) > 0) {
      // 更新缓存用户信息
      tokenService.setLoginUser(loginUser);
      return success();
    }
    return error("修改个人信息异常，请联系管理员");
  }

  /** 重置密码 */
  @Log(title = "个人信息", businessType = BusinessType.UPDATE)
  @PutMapping("/updatePwd")
  public AjaxResult updatePwd(String oldPassword, String newPassword) {
    LoginUser loginUser = getLoginUser();
    String userName = loginUser.getUsername();
    String password = loginUser.getPassword();
    if (!SecurityUtils.matchesPassword(oldPassword, password)) {
      return error("修改密码失败，旧密码错误");
    }
    if (SecurityUtils.matchesPassword(newPassword, password)) {
      return error("新密码不能与旧密码相同");
    }
    if (loginService.isPwsHistory(userName, newPassword)) {
      return error("新密码不能与历史密码相同");
    }
    String encryptNewPassword = SecurityUtils.encryptPassword(newPassword);
    if (userService.resetUserPwd(userName, encryptNewPassword) > 0) {
      tokenService.delLoginUser(loginUser.getUserId());
      AjaxResult ajax = loginAppService.login(userName, newPassword);
      ajax.put(AjaxResult.CODE_TAG, HttpStatus.SUCCESS);
      ajax.put(AjaxResult.MSG_TAG, "修改密码成功");
      return ajax;
    }
    return error("修改密码异常，请联系管理员");
  }

  /** 头像上传 */
  @Log(title = "用户头像", businessType = BusinessType.UPDATE)
  @PostMapping("/avatar")
  public AjaxResult avatar(@RequestParam("avatarfile") MultipartFile file) throws Exception {
    if (!file.isEmpty()) {
      LoginUser loginUser = getLoginUser();
      // String avatar = FileUploadUtils.upload(TwinkleConfig.getAvatarPath(), file,
      // MimeTypeUtils.IMAGE_EXTENSION);
      String avatar = "/oss/getObject?fileId=" + fileManager.upload(file);
      if (userService.updateUserAvatar(loginUser.getUsername(), avatar)) {
        AjaxResult ajax = AjaxResult.success();
        ajax.put("imgUrl", avatar);
        // 更新缓存用户头像
        loginUser.getUser().setAvatar(avatar);
        tokenService.setLoginUser(loginUser);
        return ajax;
      }
    }
    return error("上传图片异常，请联系管理员");
  }
}

