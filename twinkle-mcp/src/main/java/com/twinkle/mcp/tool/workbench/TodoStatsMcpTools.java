package com.twinkle.mcp.tool.workbench;

import com.twinkle.mcp.security.McpCaller;
import com.twinkle.workbench.appservice.WorkbenchCountAppService;
import com.twinkle.workbench.domain.vo.WorkbenchCountsVO;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 只开放当前HTTP已认证用户的待办统计，不发送消息、不接受代理身份。 */
@Component
@ConditionalOnProperty(name = "spring.ai.mcp.server.enabled", havingValue = "true")
public class TodoStatsMcpTools {
  private final WorkbenchCountAppService appService;
  private final McpCaller caller;

  /**
   * @param appService 工作台模块公开计数入口
   * @param caller 每次请求的可信主体桥接器
   */
  public TodoStatsMcpTools(WorkbenchCountAppService appService, McpCaller caller) {
    this.appService = appService;
    this.caller = caller;
  }

  /**
   * @param context SDK可信上下文，禁止从JSON参数推断主体
   * @param userId 必须等于当前已认证用户
   * @param includeOther 省略或false；true明确拒绝
   * @return 本人的只读计数
   */
  @McpTool(
      name = "get_todo_counts",
      description =
          "Read current authenticated user's todo counts only. userId must match the caller. includeOther=true and delegated queries are denied. Does not send messages.")
  public WorkbenchCountsVO getTodoCounts(
      McpSyncRequestContext context,
      @McpToolParam(description = "Current authenticated user's ID (required)", required = true)
          Long userId,
      @McpToolParam(
              description = "Must be false or omitted; cross-user statistics are not supported",
              required = false)
          Boolean includeOther) {
    return caller.invoke(context, null, () -> appService.getMyCounts(userId, includeOther));
  }
}
