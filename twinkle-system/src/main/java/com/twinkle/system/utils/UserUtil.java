package com.twinkle.system.utils;

import com.twinkle.common.utils.spring.SpringUtils;
import com.twinkle.system.domain.vo.SysUserVO;
import com.twinkle.system.service.ISysUserService;
import java.util.Optional;

public class UserUtil {
  public static Optional<SysUserVO> getUser(Long userId) {
    ISysUserService sysUserService = SpringUtils.getBean(ISysUserService.class);
    SysUserVO sysUserVO = sysUserService.getUserWithExtendProperty(userId);
    return Optional.ofNullable(sysUserVO);
  }
}

