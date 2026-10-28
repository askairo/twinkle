package com.twinkle.system.domain.assembler;

import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.system.domain.vo.PersonCandidateVO;
import java.util.List;

/** 用户实体到选人白名单视图。 */
public final class PersonPickerAssembler {
  private PersonPickerAssembler() {}

  /**
   * @param users 已过滤实体
   * @return 仅含 userId/userName/nickName 的候选
   */
  public static List<PersonCandidateVO> candidates(List<SysUser> users) {
    return users.stream().map(PersonPickerAssembler::candidate).toList();
  }

  /**
   * @param user 实体
   * @return 白名单候选；不映射手机、邮箱、角色、密码
   */
  public static PersonCandidateVO candidate(SysUser user) {
    PersonCandidateVO vo = new PersonCandidateVO();
    vo.setUserId(user.getUserId());
    vo.setUserName(user.getUserName());
    vo.setNickName(user.getNickName());
    return vo;
  }
}
