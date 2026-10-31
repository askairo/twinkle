package com.twinkle.mcp.security;

import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.security.context.PermissionContextHolder;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.mcp.domain.assembler.McpPrincipalAssembler;
import io.modelcontextprotocol.common.McpTransportContext;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;

/** 将每次已认证HTTP请求的服务端主体带入MCP工作线程；不从参数、元数据或会话初始化主体推断。 */
public final class McpCaller {
  private static final String AUTHENTICATION = McpCaller.class.getName() + ".authentication";

  /**
   * @return 当前HTTP安全过滤器验证过的主体快照，不携带密码/原始JWT/Servlet对象
   */
  public McpTransportContext capture() {
    LoginUser user = SecurityUtils.requireLoginUser();
    Authentication authentication =
        new UsernamePasswordAuthenticationToken(
            McpPrincipalAssembler.snapshot(user), null, List.of());
    return McpTransportContext.create(Map.of(AUTHENTICATION, authentication));
  }

  /**
   * @param context SDK提供的每次请求上下文，不能来自工具JSON参数
   * @param permission 本次目录权限；待办不指定菜单权限
   * @param action 已授权业务入口
   * @param <T> 返回视图类型
   * @return 业务响应；无可信传输主体时失败关闭
   */
  public <T> T invoke(McpSyncRequestContext context, String permission, Supplier<T> action) {
    Object captured =
        context == null || context.transportContext() == null
            ? null
            : context.transportContext().get(AUTHENTICATION);
    if (!(captured instanceof Authentication authentication)
        || !authentication.isAuthenticated()
        || !(authentication.getPrincipal() instanceof LoginUser)) {
      throw new ServiceException("MCP请求缺少已认证主体", HttpStatus.UNAUTHORIZED);
    }
    var previousSecurity = SecurityContextHolder.getContext();
    var previousRequest = RequestContextHolder.getRequestAttributes();
    String previousPermission = PermissionContextHolder.getContext();
    var current = SecurityContextHolder.createEmptyContext();
    current.setAuthentication(authentication);
    try {
      RequestContextHolder.resetRequestAttributes();
      PermissionContextHolder.clearContext();
      SecurityContextHolder.setContext(current);
      SecurityUtils.requireLoginUser();
      if (permission != null) PermissionContextHolder.setContext(permission);
      return action.get();
    } finally {
      PermissionContextHolder.clearContext();
      RequestContextHolder.resetRequestAttributes();
      SecurityContextHolder.setContext(previousSecurity);
      if (previousPermission != null) PermissionContextHolder.setContext(previousPermission);
      if (previousRequest != null) RequestContextHolder.setRequestAttributes(previousRequest);
    }
  }
}
