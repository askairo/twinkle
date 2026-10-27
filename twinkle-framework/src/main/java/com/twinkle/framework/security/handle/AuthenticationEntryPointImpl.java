package com.twinkle.framework.security.handle;

import java.io.IOException;
import java.io.Serializable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.utils.ServletUtils;
import com.twinkle.common.utils.StringUtils;

/**
 * 认证失败处理类 返回未授权
 * 
 * @author twinkle
 */
@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable
{
    private static final long serialVersionUID = -8970718410437077606L;

    /** @param request 当前请求 @param response 认证失败响应 @param e 认证异常 */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException
    {
        int code = HttpStatus.UNAUTHORIZED;
        String msg = StringUtils.format("请求访问：{}，认证失败，无法访问系统资源", request.getRequestURI());
        ServletUtils.renderString(response, JSON.toJSONString(AjaxResultNew.<Void>error(code, msg)));
    }
}

