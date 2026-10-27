package com.twinkle.framework.security.handle;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import com.alibaba.fastjson2.JSON;
import com.twinkle.common.constant.Constants;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.utils.MessageUtils;
import com.twinkle.common.utils.ServletUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.concurrent.DelayedAsyncExecutor;
import com.twinkle.system.async.AsyncFactory;
import com.twinkle.framework.web.service.TokenService;

/**
 * 自定义退出处理类 返回成功
 * 
 * @author twinkle
 */
@Configuration
public class LogoutSuccessHandlerImpl implements LogoutSuccessHandler
{
    @Autowired
    private TokenService tokenService;

    /**
     * 清理当前会话并通过统一延迟执行器记录退出日志。
     * @param request 当前请求
     * @param response 退出响应
     * @param authentication 当前认证（可为空）
     * @throws IOException 响应写入失败
     * @throws ServletException 容器处理失败
     */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException
    {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (StringUtils.isNotNull(loginUser))
        {
            String userName = loginUser.getUsername();
            // 删除用户缓存记录
            tokenService.delLoginUser(loginUser.getToken());
            // 记录用户退出日志
            DelayedAsyncExecutor.me().execute(AsyncFactory.recordLogininfor(userName, Constants.LOGOUT, MessageUtils.message("user.logout.success")));
        }
        ServletUtils.renderString(response, JSON.toJSONString(AjaxResultNew.<Void>success(MessageUtils.message("user.logout.success"), null)));
    }
}

