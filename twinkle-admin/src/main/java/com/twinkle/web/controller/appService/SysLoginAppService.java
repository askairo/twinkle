package com.twinkle.web.controller.appService;

import com.twinkle.common.core.domain.model.LoginBody;
import com.twinkle.framework.web.service.SysLoginService;
import com.twinkle.web.domain.vo.LoginPayloadVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SysLoginAppService {

  @Autowired private SysLoginService loginService;

  /**
   * @param loginBody 用户提交的登录信息 @return 已签发凭据，不包装HTTP响应
   */
  public LoginPayloadVO login(LoginBody loginBody) {
    // 生成令牌
    String token =
        loginService.login(
            loginBody.getUsername(),
            loginBody.getPassword(),
            loginBody.getCode(),
            loginBody.getUuid());
    return new LoginPayloadVO(token, loginService.isPwdExpire(loginBody.getUsername()));
  }

  /**
   * @param username 当前账号 @param password 验证密码 @return 已签发的新凭据
   */
  public LoginPayloadVO login(String username, String password) {
    LoginBody loginBody = new LoginBody();
    loginBody.setUsername(username);
    loginBody.setPassword(password);
    return login(loginBody);
  }
}
