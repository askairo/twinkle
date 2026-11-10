package com.twinkle.activiti.security;

import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.security.spi.LoginAuthorityContributor;
import java.util.Collection;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Grants the Activiti user role only when this application opts in. The role is not part of
 * platform login.
 */
@Component
@ConditionalOnProperty(
    prefix = "twinkle.workflow",
    name = "grant-activiti-user-role",
    havingValue = "true")
public class ActivitiLoginAuthorityContributor implements LoginAuthorityContributor {

  /**
   * @param user loaded account; the role is application-wide, not per-row
   * @return the single Activiti user authority
   */
  @Override
  public Collection<String> contribute(SysUser user) {
    return List.of("ROLE_ACTIVITI_USER");
  }
}
