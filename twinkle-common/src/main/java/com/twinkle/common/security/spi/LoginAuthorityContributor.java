package com.twinkle.common.security.spi;

import com.twinkle.common.core.domain.entity.SysUser;
import java.util.Collection;

/**
 * Adds authentication authorities for one account without baking product roles into login.
 *
 * <p>Workflow modules contribute their own roles. Login does not imply {@code ROLE_ACTIVITI_USER}.
 */
public interface LoginAuthorityContributor {

  /**
   * Returns extra authority names for the loaded account.
   *
   * @param user loaded account, never null
   * @return authority names such as {@code ROLE_*}; empty when this contributor adds nothing
   */
  Collection<String> contribute(SysUser user);
}
