package com.twinkle.web.controller.monitor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.framework.web.domain.Server;

/**
 * 服务器监控
 * 
 * @author twinkle
 */
@RestController
@RequestMapping("/monitor/server")
public class ServerController
{
    /** @return 现有权限保护的服务器信息 */
    @PreAuthorize("@ss.hasPermi('monitor:server:list')")
    @GetMapping()
    public AjaxResultNew<Server> getInfo() throws Exception
    {
        Server server = new Server();
        server.copyTo();
        return AjaxResultNew.success(server);
    }
}

