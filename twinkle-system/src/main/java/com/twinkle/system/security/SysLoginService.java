package com.twinkle.system.security;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.constant.Constants;
import com.twinkle.common.constant.UserConstants;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.exception.user.BlackListException;
import com.twinkle.common.exception.user.CaptchaException;
import com.twinkle.common.exception.user.CaptchaExpireException;
import com.twinkle.common.exception.user.UserNotExistsException;
import com.twinkle.common.exception.user.UserPasswordNotMatchException;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.MessageUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.concurrent.DelayedAsyncExecutor;
import com.twinkle.common.utils.ip.IpUtils;
import com.twinkle.framework.security.context.AuthenticationContextHolder;
import com.twinkle.framework.web.service.TokenService;
import com.twinkle.system.async.AsyncFactory;
import com.twinkle.system.service.ISysConfigService;
import com.twinkle.system.service.ISysUserService;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * 登录校验方法
 *
 * @author twinkle
 */
@Component
public class SysLoginService {
  @Autowired private TokenService tokenService;

  @Resource private AuthenticationManager authenticationManager;

  @Autowired private RedisCache redisCache;

  @Autowired private ISysUserService userService;

  @Autowired private ISysConfigService configService;

  /**
   * 登录验证
   *
   * @param username 用户名
   * @param password 密码
   * @param code 验证码
   * @param uuid 唯一标识
   * @return 结果
   */
  public String login(String username, String password, String code, String uuid) {
    // 验证码校验
    validateCaptcha(username, code, uuid);
    // 登录前置校验
    loginPreCheck(username, password);
    // 用户验证
    Authentication authentication = null;
    try {
      UsernamePasswordAuthenticationToken authenticationToken =
          new UsernamePasswordAuthenticationToken(username, password);
      AuthenticationContextHolder.setContext(authenticationToken);
      // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
      authentication = authenticationManager.authenticate(authenticationToken);
    } catch (Exception e) {
      if (e instanceof BadCredentialsException) {
        DelayedAsyncExecutor.me()
            .execute(
                AsyncFactory.recordLogininfor(
                    username,
                    Constants.LOGIN_FAIL,
                    MessageUtils.message("user.password.not.match")));
        throw new UserPasswordNotMatchException();
      } else {
        DelayedAsyncExecutor.me()
            .execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
        throw new ServiceException(e.getMessage());
      }
    } finally {
      AuthenticationContextHolder.clearContext();
    }
    DelayedAsyncExecutor.me()
        .execute(
            AsyncFactory.recordLogininfor(
                username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
    LoginUser loginUser = (LoginUser) authentication.getPrincipal();
    recordLoginInfo(loginUser.getUserId());
    // 生成token
    return tokenService.createToken(loginUser);
  }

  /**
   * 校验验证码
   *
   * @param username 用户名
   * @param code 验证码
   * @param uuid 唯一标识
   * @return 结果
   */
  public void validateCaptcha(String username, String code, String uuid) {
    boolean captchaEnabled = configService.selectCaptchaEnabled();
    if (captchaEnabled) {
      String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
      String captcha = redisCache.getCacheObject(verifyKey);
      if (captcha == null) {
        DelayedAsyncExecutor.me()
            .execute(
                AsyncFactory.recordLogininfor(
                    username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
        throw new CaptchaExpireException();
      }
      redisCache.deleteObject(verifyKey);
      if (!code.equalsIgnoreCase(captcha)) {
        DelayedAsyncExecutor.me()
            .execute(
                AsyncFactory.recordLogininfor(
                    username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
        throw new CaptchaException();
      }
    }
  }

  /**
   * 登录前置校验
   *
   * @param username 用户名
   * @param password 用户密码
   */
  public void loginPreCheck(String username, String password) {
    // 用户名或密码为空 错误
    if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password)) {
      DelayedAsyncExecutor.me()
          .execute(
              AsyncFactory.recordLogininfor(
                  username, Constants.LOGIN_FAIL, MessageUtils.message("not.null")));
      throw new UserNotExistsException();
    }
    // 密码如果不在指定范围内 错误
    if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
        || password.length() > UserConstants.PASSWORD_MAX_LENGTH
        || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
      DelayedAsyncExecutor.me()
          .execute(
              AsyncFactory.recordLogininfor(
                  username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
      throw new UserPasswordNotMatchException();
    }
    // 用户名不在指定范围内 错误
    if (username.length() < UserConstants.USERNAME_MIN_LENGTH
        || username.length() > UserConstants.USERNAME_MAX_LENGTH) {
      DelayedAsyncExecutor.me()
          .execute(
              AsyncFactory.recordLogininfor(
                  username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
      throw new UserPasswordNotMatchException();
    }
    // IP黑名单校验
    String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
    if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr())) {
      DelayedAsyncExecutor.me()
          .execute(
              AsyncFactory.recordLogininfor(
                  username, Constants.LOGIN_FAIL, MessageUtils.message("login.blocked")));
      throw new BlackListException();
    }
  }

  /**
   * 记录登录信息
   *
   * @param userId 用户ID
   */
  public void recordLoginInfo(Long userId) {
    SysUser sysUser = new SysUser();
    sysUser.setUserId(userId);
    sysUser.setLoginIp(IpUtils.getIpAddr());
    sysUser.setLoginDate(DateUtils.getNowDate());
    userService.updateUserProfile(sysUser);
  }

  /**
   * 判断密码是否过期
   *
   * @param username 用户名
   * @return 是否过期
   */
  public boolean isPwdExpire(String username) {
    SysUser sysUser = userService.selectUserByUserName(username);
    if (ObjectUtil.isNull(sysUser)) {
      return false;
    }

    Date pwdTime = sysUser.getPwdTime();
    return ObjectUtil.isNull(pwdTime) || DateUtil.betweenMonth(pwdTime, DateUtil.date(), true) >= 3;
  }

  /**
   * 判断密码是否使用过
   *
   * @param username 用户名
   * @param newPassword 新密码
   * @return 是否使用过
   */
  public boolean isPwsHistory(String username, String newPassword) {
    SysUser sysUser = userService.selectUserByUserName(username);
    if (ObjectUtil.isNull(sysUser)) {
      return false;
    }

    List<String> list = StrUtil.split(sysUser.getHistoryPwd(), ",");
    return list.stream().anyMatch(item -> SecurityUtils.matchesPassword(newPassword, item));
  }
}
