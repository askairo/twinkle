package com.twinkle.system.listener;

import cn.hutool.core.util.ObjectUtil;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.system.event.SysUserUpdatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 监听用户更新事件
 * 用于更新redis中指定用户信息（当前在线的，管理员修改其他用户的场景）
 */
@Slf4j
@Component
public class SysUserUpdatedEventListener implements ApplicationListener<SysUserUpdatedEvent> {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private RedisCache redisCache;

    @Value("${token.expireTime}")
    private int expireTime;

    @Override
    public void onApplicationEvent(SysUserUpdatedEvent event) {
        String userName = event.getUserName();
        if (StringUtils.isBlank(userName)) {
            return;
        }

        // 获取相关用户列表
        List<LoginUser> users = getUserAssociatedWithUserName(userName);
        log.info("用户{}更新，共{}个登录中的该用户", userName, users.size());
        if (CollectionUtils.isEmpty(users)) {
            return;
        }

        // 更新redis缓存
        users.forEach(loginUser -> {
            // 加载最新的用户信息
            LoginUser user = (LoginUser) userDetailsService.loadUserByUsername(loginUser.getUsername());
            if (ObjectUtil.isNotNull(user)) {
                // 替换登录信息中角色相关的信息（SysUser里面包含Roles）
                loginUser.setAuthorities((List<SimpleGrantedAuthority>) user.getAuthorities());
                loginUser.setUser(user.getUser());
                loginUser.setPermissions(user.getPermissions());
                loginUser.setSubordinateUserIds(user.getSubordinateUserIds());
                loginUser.setSubordinateUserNames(user.getSubordinateUserNames());
                loginUser.setSubordinateNickNames(user.getSubordinateNickNames());
                redisCache.setCacheObject(CacheConstants.LOGIN_TOKEN_KEY + loginUser.getToken(), loginUser, expireTime, TimeUnit.MINUTES);
                log.info("用户{}登录信息更新成功", loginUser.getUsername());
            }
        });
    }

    /**
     * 获取当前登录的用户（指定userName）
     *
     * @param userName 用户账号
     * @return 用户列表
     */
    private List<LoginUser> getUserAssociatedWithUserName(String userName) {
        // 获取在线用户信息key
        Collection<String> keys = redisCache.keys(CacheConstants.LOGIN_TOKEN_KEY + "*");
        List<LoginUser> userOnlineList = new ArrayList<LoginUser>();
        for (String key : keys) {
            // 获取用户信息
            LoginUser user = redisCache.getCacheObject(key);
            // 如果用户信息中包含当前角色，则添加到用户列表中
            if (ObjectUtil.isNotNull(user) && StringUtils.equals(user.getUsername(), userName)) {
                userOnlineList.add(user);
            }
        }
        return userOnlineList;
    }
}

