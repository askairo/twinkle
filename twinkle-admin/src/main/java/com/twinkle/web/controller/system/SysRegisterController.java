package com.twinkle.web.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.model.RegisterBody;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.framework.web.service.SysRegisterService;
import com.twinkle.system.service.ISysConfigService;

/**
 * 注册验证
 * 
 * @author twinkle
 */
@RestController
public class SysRegisterController extends BaseController
{
    @Autowired
    private SysRegisterService registerService;

    @Autowired
    private ISysConfigService configService;

    /** @param user 注册资料 @return 受既有注册开关控制的结果 */
    @PostMapping("/register")
    public AjaxResultNew<Void> register(@RequestBody RegisterBody user)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return AjaxResultNew.error("当前系统没有开启注册功能！");
        }
        String msg = registerService.register(user);
        return StringUtils.isEmpty(msg) ? AjaxResultNew.success() : AjaxResultNew.error(msg);
    }
}

