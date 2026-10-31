package com.twinkle.mcp.config;

import com.twinkle.mcp.security.McpCaller;
import com.twinkle.mcp.security.McpSessionGuardFilter;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import java.time.Clock;
import java.time.Duration;
import org.springframework.ai.mcp.server.common.autoconfigure.properties.McpServerStreamableHttpProperties;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcStreamableServerTransportProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/** MCP显式启用后使用平台JWT主体，只支持受保护的固定/mcp、STREAMABLE/SYNC组合。 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.ai.mcp.server.enabled", havingValue = "true")
@EnableConfigurationProperties(McpServerStreamableHttpProperties.class)
public class McpSecurityConfiguration {
  private static final Duration SESSION_IDLE = Duration.ofMinutes(10);
  private static final int MAX_SESSIONS = 256;

  /**
   * @return 每次请求的可信主体桥接器，不启用全局ThreadLocal继承或Reactor钩子
   */
  @Bean
  public McpCaller mcpCaller() {
    return new McpCaller();
  }

  /**
   * @return 位于Spring Security过滤器之后的有界会话所有权保护，不影响普通REST
   */
  @Bean
  public FilterRegistrationBean<McpSessionGuardFilter> mcpSessionGuard() {
    var bean =
        new FilterRegistrationBean<>(
            new McpSessionGuardFilter(Clock.systemUTC(), SESSION_IDLE, MAX_SESSIONS));
    bean.setName("twinkleMcpSessionGuard");
    bean.setOrder(-90);
    bean.setAsyncSupported(true);
    bean.addUrlPatterns("/mcp");
    return bean;
  }

  /**
   * @param mapper SDK专用Jackson3映射器
   * @param properties SDK传输配置
   * @param caller 可信HTTP主体提取器
   * @param protocol 必须STREAMABLE，其他模式尚未认证
   * @param type 必须SYNC，其他模式尚未认证
   * @return 每次HTTP请求携带主体、会话数量/空闲时间有界的传输层
   */
  @Bean
  public WebMvcStreamableServerTransportProvider webMvcStreamableServerTransportProvider(
      @Qualifier("mcpServerJsonMapper") JsonMapper mapper,
      McpServerStreamableHttpProperties properties,
      McpCaller caller,
      @Value("${spring.ai.mcp.server.protocol:STREAMABLE}") String protocol,
      @Value("${spring.ai.mcp.server.type:SYNC}") String type) {
    if (!"STREAMABLE".equals(protocol)
        || !"SYNC".equals(type)
        || !"/mcp".equals(properties.getMcpEndpoint())) {
      throw new IllegalStateException("Twinkle MCP仅支持受保护的/mcp STREAMABLE/SYNC配置");
    }
    return WebMvcStreamableServerTransportProvider.builder()
        .jsonMapper(new JacksonMcpJsonMapper(mapper))
        .mcpEndpoint("/mcp")
        .disallowDelete(properties.isDisallowDelete())
        .keepAliveInterval(properties.getKeepAliveInterval())
        .sessionIdleTimeout(SESSION_IDLE)
        .maxSessions(MAX_SESSIONS)
        .contextExtractor(request -> caller.capture())
        .build();
  }
}
