package com.twinkle.system.security;

import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.enums.UserStatus;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.security.spi.LoginAuthorityContributor;
import com.twinkle.common.utils.MessageUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.system.service.ISysUserService;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 用户验证处理
 *
 * @author twinkle
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
  private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

  @Autowired private ISysUserService userService;

  @Autowired private SysPasswordService passwordService;

  @Autowired private SysPermissionService permissionService;

  @Autowired private ObjectProvider<LoginAuthorityContributor> authorityContributors;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    SysUser user = userService.selectUserByUserName(username);
    if (StringUtils.isNull(user)) {
      log.info("登录用户：{} 不存在.", username);
      throw new ServiceException(MessageUtils.message("user.not.exists"));
    } else if (UserStatus.DELETED.getCode().equals(user.getDelFlag())) {
      log.info("登录用户：{} 已被删除.", username);
      throw new ServiceException(MessageUtils.message("user.password.delete"));
    } else if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
      log.info("登录用户：{} 已被停用.", username);
      throw new ServiceException(MessageUtils.message("user.blocked"));
    }

    // 密码验证
    passwordService.validate(user);

    if (user.isAdmin()) {
      user.setColumnPermissions(Collections.singleton("*"));
    }
    return createLoginUser(user);
  }

  /**
   * Builds the authenticated principal. Workflow authorities are contributed by the consumer, not
   * implied for every login.
   *
   * @param user loaded account
   * @return security principal
   */
  public UserDetails createLoginUser(SysUser user) {
    Set<String> postCode = new HashSet<>();
    authorityContributors.forEach(contributor -> postCode.addAll(contributor.contribute(user)));
    postCode.addAll(
        user.getRoles().stream().map(s -> s.getRoleName()).collect(Collectors.toList()));
    List<SimpleGrantedAuthority> collect =
        postCode.stream().map(s -> new SimpleGrantedAuthority(s)).collect(Collectors.toList());
    LoginUser loginUser =
        new LoginUser(
            user.getUserId(),
            user.getDeptId(),
            user,
            permissionService.getMenuPermission(user),
            collect);
    fillDirectSubordinates(loginUser);
    return loginUser;
  }

  private void fillDirectSubordinates(LoginUser loginUser) {
    if (loginUser == null || loginUser.getUserId() == null || loginUser.getUserId() <= 0) {
      return;
    }
    List<SysUser> subordinates = userService.selectDirectSubordinates(loginUser.getUserId());
    loginUser.setSubordinateUserIds(
        subordinates.stream()
            .map(SysUser::getUserId)
            .filter(StringUtils::isNotNull)
            .collect(Collectors.toSet()));
    loginUser.setSubordinateUserNames(
        subordinates.stream()
            .map(SysUser::getUserName)
            .filter(StringUtils::isNotBlank)
            .collect(Collectors.toSet()));
    loginUser.setSubordinateNickNames(
        subordinates.stream()
            .map(SysUser::getNickName)
            .filter(StringUtils::isNotBlank)
            .collect(Collectors.toSet()));
  }
}
