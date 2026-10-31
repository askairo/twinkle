package com.twinkle.web.domain.assembler;

import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.web.domain.vo.AvatarResponse;
import com.twinkle.web.domain.vo.CaptchaResponse;
import com.twinkle.web.domain.vo.LoginPayloadVO;
import com.twinkle.web.domain.vo.LoginResponse;
import com.twinkle.web.domain.vo.ProfileResponse;
import com.twinkle.web.domain.vo.SessionInfoResponse;
import com.twinkle.workbench.domain.vo.PersonalWorkbenchCapabilitiesVO;
import java.util.Set;

/** 只映射HTTP展示字段，不参与认证、权限或凭据生成。 */
public final class SessionResponseAssembler {
  /** 不允许实例化。 */
  private SessionResponseAssembler() {}

  /**
   * @param payload 已签发凭据 @param message 返回消息 @return 顶层登录响应
   */
  public static LoginResponse login(LoginPayloadVO payload, String message) {
    var response = success(new LoginResponse(), message);
    response.setToken(payload.token());
    response.setPwdExpire(payload.pwdExpire());
    return response;
  }

  /**
   * @param message 失败原因 @return 不含凭据的失败响应
   */
  public static LoginResponse loginFailure(String message) {
    return failure(new LoginResponse(), message);
  }

  /**
   * @param user 当前用户 @param roles 角色标识 @param posts 岗位名称 @param permissions 菜单权限
   * @param capabilities 可选工作台声明 @return 兼容getInfo响应
   */
  public static SessionInfoResponse info(
      SysUser user,
      Set<String> roles,
      Set<String> posts,
      Set<String> permissions,
      PersonalWorkbenchCapabilitiesVO capabilities) {
    var response = success(new SessionInfoResponse(), "操作成功");
    response.setUser(user);
    response.setRoles(roles);
    response.setPosts(posts);
    response.setPermissions(permissions);
    response.setPlatformStores(user.getPlatformStoreIds());
    response.setColumnPermissions(user.getColumnPermissions());
    response.setPersonalWorkbench(capabilities);
    return response;
  }

  /**
   * @param user 当前用户 @param roles 角色展示 @param posts 岗位展示 @return 个人资料响应
   */
  public static ProfileResponse profile(SysUser user, String roles, String posts) {
    var response = success(new ProfileResponse(), "操作成功");
    response.setData(user);
    response.setRoleGroup(roles);
    response.setPostGroup(posts);
    return response;
  }

  /**
   * @param path 受控头像路径 @return 头像上传成功响应
   */
  public static AvatarResponse avatar(String path) {
    var response = success(new AvatarResponse(), "操作成功");
    response.setImgUrl(path);
    return response;
  }

  /**
   * @param message 失败原因 @return 不含头像路径的失败响应
   */
  public static AvatarResponse avatarFailure(String message) {
    return failure(new AvatarResponse(), message);
  }

  /**
   * @param enabled 是否启用 @param uuid 可选验证码标识 @param image 可选Base64图片
   * @return 保持旧字段省略规则的验证码响应
   */
  public static CaptchaResponse captcha(boolean enabled, String uuid, String image) {
    var response = success(new CaptchaResponse(), "操作成功");
    response.setCaptchaEnabled(enabled);
    response.setUuid(uuid);
    response.setImg(image);
    return response;
  }

  /**
   * @param message 失败原因 @return 不含challenge的失败响应
   */
  public static CaptchaResponse captchaFailure(String message) {
    return failure(new CaptchaResponse(), message);
  }

  /**
   * @param response 具体端点响应 @param message 返回消息 @param <R> 响应类型 @return 成功响应
   */
  private static <R extends ApiResult<?>> R success(R response, String message) {
    response.setCode(HttpStatus.SUCCESS);
    response.setMsg(message);
    return response;
  }

  /**
   * @param response 具体端点响应 @param message 失败原因 @param <R> 响应类型 @return 失败响应
   */
  private static <R extends ApiResult<?>> R failure(R response, String message) {
    response.setCode(HttpStatus.ERROR);
    response.setMsg(message);
    return response;
  }
}
