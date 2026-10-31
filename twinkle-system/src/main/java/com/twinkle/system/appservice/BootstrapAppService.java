package com.twinkle.system.appservice;

import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 首次管理员创建；已有账号永不重置，秘密不进入 SQL 或日志。 */
@Service
@RequiredArgsConstructor
public class BootstrapAppService {
  private final ISysUserService userService;

  /**
   * 在全新数据库创建固定管理员 ID，与平台超级管理员判断一致。
   *
   * @param username 管理员账号
   * @param password 本地安全配置提供的明文密码，仅用于本次散列
   * @return 是否首次创建
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean initializeAdministrator(String username, String password) {
    SysUser existing = userService.selectUserById(1L);
    if (existing != null) {
      if (!existing.getUserName().equals(username)) {
        throw new IllegalStateException("管理员账号与本地配置不一致，请核对数据库，初始化不会覆盖现有账号。");
      }
      return false;
    }
    if (username == null
        || !username.matches("[a-zA-Z][a-zA-Z0-9_]{2,29}")
        || password == null
        || password.length() < 5) {
      throw new IllegalArgumentException("首次管理员需要合法账号和至少 5 位密码。");
    }
    SysUser user = new SysUser(1L);
    user.setUserName(username);
    user.setNickName("Twinkle 管理员");
    user.setDeptId(100L);
    user.setPassword(SecurityUtils.encryptPassword(password));
    user.setStatus("0");
    user.setCreateBy("bootstrap");
    user.setRoleIds(new Long[] {1L});
    user.setPostIds(new Long[] {1L});
    userService.insertUser(user);
    return true;
  }
}
