package com.twinkle.system.appservice;

import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 跨模块引用系统用户的公开边界。 */
@Service
@RequiredArgsConstructor
public class UserReferenceAppService {
  private final ISysUserService users;

  /**
   * 验证流程参与人是有效账号。
   *
   * @param username 参与人账号
   * @return 有效用户实体
   */
  public SysUser requireActive(String username) {
    SysUser user = users.selectUserByUserName(username);
    if (user == null || !"0".equals(user.getStatus()) || !"0".equals(user.getDelFlag())) {
      throw new ServiceException("审批人账号不可用，请选择正常状态的用户。");
    }
    return user;
  }
}
