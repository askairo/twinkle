package com.twinkle.web.controller.appService;

import com.twinkle.common.constant.Constants;
import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.common.core.domain.model.LoginBody;
import com.twinkle.framework.web.service.SysLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SysLoginAppService {

  @Autowired private SysLoginService loginService;

  public AjaxResult login(LoginBody loginBody) {
    AjaxResult ajax = AjaxResult.success();
    // 生成令牌
    String token =
        loginService.login(
            loginBody.getUsername(),
            loginBody.getPassword(),
            loginBody.getCode(),
            loginBody.getUuid());
    ajax.put(Constants.TOKEN, token);
    ajax.put(Constants.PWD_EXPIRE, loginService.isPwdExpire(loginBody.getUsername()));
    return ajax;
  }

  public AjaxResult login(String username, String password) {
    LoginBody loginBody = new LoginBody();
    loginBody.setUsername(username);
    loginBody.setPassword(password);
    return login(loginBody);
  }
}

