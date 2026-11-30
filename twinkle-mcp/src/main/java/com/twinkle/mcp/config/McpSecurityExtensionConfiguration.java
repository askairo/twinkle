package com.twinkle.mcp.config;

import com.twinkle.common.security.spi.SecurityAuthorizationCustomizer;
import com.twinkle.common.security.spi.SecurityEntryPointCustomizer;
import com.twinkle.mcp.security.McpAuthenticatedContinuation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authorization.AuthenticatedAuthorizationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManagers;

/**
 * Product MCP extensions for platform security assembly. Platform defaults do not hardcode {@code
 * /mcp} or {@code spring.ai.mcp.server.enabled}; this class registers the historical main-site
 * rules via SPI.
 */
@Configuration(proxyBeanMethods = false)
public class McpSecurityExtensionConfiguration {

  /**
   * Authorize MCP continuations and the guarded {@code /mcp} endpoint. When MCP is disabled, {@code
   * /mcp} remains denied even for authenticated callers (same as the former product
   * SecurityConfig).
   *
   * @param mcpEnabled {@code spring.ai.mcp.server.enabled}
   * @return authorization customizer registered before platform permit-all / authenticated rules
   */
  @Bean
  public SecurityAuthorizationCustomizer mcpSecurityAuthorizationCustomizer(
      @Value("${spring.ai.mcp.server.enabled:false}") boolean mcpEnabled) {
    return authorize ->
        authorize
            .requestMatchers(McpAuthenticatedContinuation::matches)
            .permitAll()
            .requestMatchers("/mcp")
            .access(
                AuthorizationManagers.allOf(
                    (authentication, context) -> new AuthorizationDecision(mcpEnabled),
                    AuthenticatedAuthorizationManager.authenticated()));
  }

  /**
   * MCP unauthenticated clients receive a raw HTTP 401 instead of the ApiResult envelope.
   *
   * @return entry-point customizer
   */
  @Bean
  public SecurityEntryPointCustomizer mcpSecurityEntryPointCustomizer() {
    return (request, response, failure) -> {
      if ((request.getContextPath() + "/mcp").equals(request.getRequestURI())) {
        response.sendError(401);
        return true;
      }
      return false;
    };
  }
}
