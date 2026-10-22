package com.twinkle.system.async;

import java.util.TimerTask;

import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.system.domain.BizOperationLog;
import com.twinkle.system.service.IBizOperationLogService;
import com.twinkle.system.service.IOperationLogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.twinkle.common.constant.Constants;
import com.twinkle.common.utils.LogUtils;
import com.twinkle.common.utils.ServletUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.ip.AddressUtils;
import com.twinkle.common.utils.ip.IpUtils;
import com.twinkle.common.utils.spring.SpringUtils;
import com.twinkle.system.domain.SysLogininfor;
import com.twinkle.system.domain.SysOperLog;
import com.twinkle.system.service.ISysLogininforService;
import com.twinkle.system.service.ISysOperLogService;
import eu.bitwalker.useragentutils.UserAgent;

/**
 * 异步工厂（产生任务用）
 * 
 * @author twinkle
 */
public class AsyncFactory
{
    private static final Logger sys_user_logger = LoggerFactory.getLogger("sys-user");

    /**
     * 记录登录信息
     * 
     * @param username 用户名
     * @param status 状态
     * @param message 消息
     * @param args 列表
     * @return 任务task
     */
    public static TimerTask recordLogininfor(final String username, final String status, final String message,
            final Object... args)
    {
        final UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        final String ip = IpUtils.getIpAddr();
        return new TimerTask()
        {
            @Override
            public void run()
            {
                String address = AddressUtils.getRealAddressByIP(ip);
                StringBuilder s = new StringBuilder();
                s.append(LogUtils.getBlock(ip));
                s.append(address);
                s.append(LogUtils.getBlock(username));
                s.append(LogUtils.getBlock(status));
                s.append(LogUtils.getBlock(message));
                // 打印信息到日志
                sys_user_logger.info(s.toString(), args);
                // 获取客户端操作系统
                String os = userAgent.getOperatingSystem().getName();
                // 获取客户端浏览器
                String browser = userAgent.getBrowser().getName();
                // 封装对象
                SysLogininfor logininfor = new SysLogininfor();
                logininfor.setUserName(username);
                logininfor.setIpaddr(ip);
                logininfor.setLoginLocation(address);
                logininfor.setBrowser(browser);
                logininfor.setOs(os);
                logininfor.setMsg(message);
                // 日志状态
                if (StringUtils.equalsAny(status, Constants.LOGIN_SUCCESS, Constants.LOGOUT, Constants.REGISTER))
                {
                    logininfor.setStatus(Constants.SUCCESS);
                }
                else if (Constants.LOGIN_FAIL.equals(status))
                {
                    logininfor.setStatus(Constants.FAIL);
                }
                // 插入数据
                SpringUtils.getBean(ISysLogininforService.class).insertLogininfor(logininfor);
            }
        };
    }

    /**
     * 操作日志记录
     * 
     * @param operLog 操作日志信息
     * @return 任务task
     */
    public static TimerTask recordOper(final SysOperLog operLog)
    {
        return new TimerTask()
        {
            @Override
            public void run()
            {
                // 远程查询操作地点
                operLog.setOperLocation(AddressUtils.getRealAddressByIP(operLog.getOperIp()));
                SpringUtils.getBean(ISysOperLogService.class).insertOperlog(operLog);
            }
        };
    }

    public static TimerTask recordOperationLog(Object oldResult, Object newResult, EnableOperateLog enableOperateLog)
    {
        return new TimerTask()
        {
            @Override
            public void run()
            {
                SpringUtils.getBean(IOperationLogManager.class).recordOperationLog(oldResult,newResult,enableOperateLog);
            }
        };
    }

    public static TimerTask recordOperationLog(BizOperationLog operationLog)
    {
        return new TimerTask()
        {
            @Override
            public void run()
            {
                SpringUtils.getBean(IBizOperationLogService.class).insertBizOperationLog(operationLog);
            }
        };
    }
}

