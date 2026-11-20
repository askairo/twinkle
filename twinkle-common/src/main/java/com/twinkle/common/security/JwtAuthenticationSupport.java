package com.twinkle.common.security;

import com.twinkle.common.core.domain.model.LoginUser;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Ordinary-jar contract for JWT identity resolution used by the product security filter assembly.
 *
 * <p>Compile-time type surface only — filter chain wiring ({@code SecurityFilterChain}, MCP permit
 * rules, logout) stays in product {@code twinkle-framework} and must not be packed into the
 * platform aggregate starter by this card.
 */
public interface JwtAuthenticationSupport {

  /**
   * @param request current HTTP request carrying the token header
   * @return resolved login user, or {@code null} when absent/invalid
   */
  LoginUser getLoginUser(HttpServletRequest request);

  /**
   * @param loginUser authenticated login user whose token TTL may be refreshed
   */
  void verifyToken(LoginUser loginUser);
}
