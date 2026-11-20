package com.twinkle.framework.security.filter;

import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.security.JwtAuthenticationSupport;
import com.twinkle.common.security.context.PermissionContextHolder;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * JWT filter assembly. Depends on ordinary-jar {@link JwtAuthenticationSupport}; filter-chain
 * wiring stays in {@link com.twinkle.framework.config.SecurityConfig} (not aggregate starter).
 *
 * @author twinkle
 */
@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {
  @Autowired private JwtAuthenticationSupport jwtAuthenticationSupport;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    try {
      LoginUser loginUser = jwtAuthenticationSupport.getLoginUser(request);
      if (StringUtils.isNotNull(loginUser)
          && StringUtils.isNull(SecurityUtils.getAuthentication())) {
        jwtAuthenticationSupport.verifyToken(loginUser);
        UsernamePasswordAuthenticationToken authenticationToken =
            new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
      }
      chain.doFilter(request, response);
    } finally {
      PermissionContextHolder.clearContext();
    }
  }
}
