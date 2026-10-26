package com.twinkle.framework.config;

import com.twinkle.framework.security.filter.JwtAuthenticationTokenFilter;
import com.twinkle.framework.security.handle.AuthenticationEntryPointImpl;
import com.twinkle.framework.security.handle.LogoutSuccessHandlerImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import jakarta.servlet.DispatcherType;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.DispatcherTypeRequestMatcher;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.web.filter.CorsFilter;

/** Twinkle 无状态认证与方法权限；文件、流程和管理接口默认必须认证。 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
  private final AuthenticationEntryPointImpl unauthorizedHandler;
  private final LogoutSuccessHandlerImpl logoutSuccessHandler;
  private final JwtAuthenticationTokenFilter authenticationTokenFilter;
  private final CorsFilter corsFilter;

  /**
   * 配置最小公开入口，其他 API 由 JWT 和方法权限保护。
   * @param http Spring Security 配置
   * @return 过滤器链
   * @throws Exception 配置失败
   */
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(authorize -> authorize
            // MCP streamable endpoint: REQUEST + ASYNC/ERROR dispatchers (client disconnect paths).
            .requestMatchers("/mcp").permitAll()
            .requestMatchers(
                new AndRequestMatcher(
                    new DispatcherTypeRequestMatcher(DispatcherType.ASYNC),
                    PathPatternRequestMatcher.pathPattern("/mcp")),
                new AndRequestMatcher(
                    new DispatcherTypeRequestMatcher(DispatcherType.ERROR),
                    PathPatternRequestMatcher.pathPattern("/mcp")))
            .permitAll()
            .requestMatchers("/login", "/captchaImage", "/register", "/actuator/health", "/error",
                "/swagger-ui.html", "/swagger-ui/**", "/doc.html", "/webjars/**", "/v3/api-docs/**").permitAll()
            .anyRequest().authenticated())
        .exceptionHandling(config -> config.authenticationEntryPoint(unauthorizedHandler))
        .logout(config -> config.logoutUrl("/logout").logoutSuccessHandler(logoutSuccessHandler));
    http.addFilterBefore(authenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);
    http.addFilterBefore(corsFilter, JwtAuthenticationTokenFilter.class);
    http.addFilterBefore(corsFilter, LogoutFilter.class);
    return http.build();
  }

  /**
   * 提供平台密码散列。
   * @return BCrypt 编码器
   */
  @Bean
  public BCryptPasswordEncoder bCryptPasswordEncoder() { return new BCryptPasswordEncoder(); }

  /**
   * 获取账号认证管理器。
   * @param configuration Spring 认证配置
   * @return 认证管理器
   * @throws Exception 初始化失败
   */
  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
    return configuration.getAuthenticationManager();
  }
}
