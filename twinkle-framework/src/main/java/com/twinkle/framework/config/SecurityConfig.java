package com.twinkle.framework.config;

import com.twinkle.common.constant.Constants;
import com.twinkle.framework.config.properties.TwinkleSecurityProperties;
import com.twinkle.framework.security.filter.JwtAuthenticationTokenFilter;
import com.twinkle.framework.security.handle.AuthenticationEntryPointImpl;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authorization.AuthenticatedAuthorizationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManagers;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.web.filter.CorsFilter;

/**
 * Product security filter-chain assembly (JWT / logout / MCP).
 *
 * <p>Compile-time contracts ({@link com.twinkle.common.security.JwtAuthenticationSupport}, login
 * types) live on ordinary jars. This {@link SecurityFilterChain} stays in product framework and is
 * intentionally <strong>not</strong> packed into {@code com.twinkle.platform:twinkle-starter}.
 * Public paths are externalized via {@link TwinkleSecurityProperties}.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(TwinkleSecurityProperties.class)
@RequiredArgsConstructor
public class SecurityConfig {
  private static final List<String> DEFAULT_PERMIT_ALL =
      List.of(
          "/login",
          "/captchaImage",
          "/register",
          "/actuator/health",
          "/error",
          "/swagger-ui.html",
          "/swagger-ui/**",
          "/doc.html",
          "/webjars/**",
          "/v3/api-docs/**");

  private final AuthenticationEntryPointImpl unauthorizedHandler;
  private final LogoutSuccessHandler logoutSuccessHandler;
  private final JwtAuthenticationTokenFilter authenticationTokenFilter;
  private final CorsFilter corsFilter;
  private final TwinkleSecurityProperties securityProperties;

  @Value("${spring.ai.mcp.server.enabled:false}")
  private boolean mcpEnabled;

  /**
   * 配置最小公开入口，其他 API 由 JWT 和方法权限保护。
   *
   * @param http Spring Security 配置
   * @return 过滤器链
   * @throws Exception 配置失败
   */
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    String[] permitAll = resolvePermitAll();
    http.csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            authorize ->
                authorize
                    // Only continuations of this same server-authenticated MCP request may finish
                    // an SSE response.
                    .requestMatchers(SecurityConfig::isAuthenticatedMcpContinuation)
                    .permitAll()
                    .requestMatchers("/mcp")
                    .access(
                        AuthorizationManagers.allOf(
                            (authentication, context) -> new AuthorizationDecision(mcpEnabled),
                            AuthenticatedAuthorizationManager.authenticated()))
                    .requestMatchers(permitAll)
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .exceptionHandling(
            config ->
                config.authenticationEntryPoint(
                    (request, response, failure) -> {
                      if ((request.getContextPath() + "/mcp").equals(request.getRequestURI()))
                        response.sendError(401);
                      else unauthorizedHandler.commence(request, response, failure);
                    }))
        .logout(config -> config.logoutUrl("/logout").logoutSuccessHandler(logoutSuccessHandler));
    http.addFilterBefore(authenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);
    http.addFilterBefore(corsFilter, JwtAuthenticationTokenFilter.class);
    http.addFilterBefore(corsFilter, LogoutFilter.class);
    return http.build();
  }

  private String[] resolvePermitAll() {
    List<String> configured = securityProperties.getPermitAll();
    if (configured == null || configured.isEmpty()) {
      return DEFAULT_PERMIT_ALL.toArray(String[]::new);
    }
    return configured.toArray(String[]::new);
  }

  /**
   * @param request 当前派发请求；同名HTTP头不能代替服务端属性
   * @return 仅已通过JWT/会话保护的原请求ASYNC或ERROR派发可完成响应
   */
  public static boolean isAuthenticatedMcpContinuation(HttpServletRequest request) {
    return (request.getContextPath() + "/mcp").equals(request.getRequestURI())
        && (request.getDispatcherType() == DispatcherType.ASYNC
            || request.getDispatcherType() == DispatcherType.ERROR)
        && Boolean.TRUE.equals(request.getAttribute(Constants.MCP_AUTHENTICATED_REQUEST));
  }

  /**
   * 提供平台密码散列。
   *
   * @return BCrypt 编码器
   */
  @Bean
  public BCryptPasswordEncoder bCryptPasswordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * 获取账号认证管理器。
   *
   * @param configuration Spring 认证配置
   * @return 认证管理器
   * @throws Exception 初始化失败
   */
  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
      throws Exception {
    return configuration.getAuthenticationManager();
  }
}
