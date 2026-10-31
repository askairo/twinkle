package com.twinkle.system.domain.vo;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record SysUserVO(
    Long userId,
    String username,
    String nickName,
    List<UserExtendPropertyVO> userExtendPropertyVOS) {

  public static SysUserVO of(
      Long userId,
      String userName,
      String nickName,
      List<UserExtendPropertyVO> userExtendPropertyVOS) {
    return new SysUserVO(userId, userName, nickName, userExtendPropertyVOS);
  }

  public Optional<String> extendPropertyValue(String type) {
    return userExtendPropertyVOS.stream()
        .filter(vo -> Objects.equals(type, vo.getType()))
        .map(UserExtendPropertyVO::getValue)
        .findFirst();
  }
}
