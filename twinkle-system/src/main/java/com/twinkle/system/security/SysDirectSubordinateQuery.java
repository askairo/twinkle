package com.twinkle.system.security;

import com.twinkle.common.security.spi.DirectSubordinateQuery;
import com.twinkle.common.security.spi.SubordinateIdentity;
import com.twinkle.system.service.ISysUserService;
import java.util.List;
import org.springframework.stereotype.Component;

/** System-module adapter from user records to the field-permission subordinate query. */
@Component
public class SysDirectSubordinateQuery implements DirectSubordinateQuery {

  private final ISysUserService users;

  /**
   * @param users system user query, owned by this module
   */
  public SysDirectSubordinateQuery(ISysUserService users) {
    this.users = users;
  }

  /**
   * Maps direct reports to identity values and drops the system entity at this boundary.
   *
   * @param leaderId leader user id
   * @return direct-report identities
   */
  @Override
  public List<SubordinateIdentity> findDirectSubordinates(Long leaderId) {
    return users.selectDirectSubordinates(leaderId).stream()
        .map(
            user ->
                new SubordinateIdentity(user.getUserId(), user.getUserName(), user.getNickName()))
        .toList();
  }
}
