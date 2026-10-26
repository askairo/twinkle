package com.twinkle.mcp.tool.workbench;

import com.twinkle.mcp.appservice.workbench.TodoStatsMcpAppService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Workbench todo statistics for AI (read-only counts; no messaging). */
@Component
public class TodoStatsMcpTools {
  private final TodoStatsMcpAppService appService;

  public TodoStatsMcpTools(TodoStatsMcpAppService appService) {
    this.appService = appService;
  }

  @McpTool(
      name = "get_todo_counts",
      description =
          "Query Twinkle workbench todo statistics. Aggregates TodoCountFetcher counts by userId; "
              + "optional includeOther returns other-people todos. Does not send messages.")
  public TodoStatsMcpAppService.TodoCountsResult getTodoCounts(
      @McpToolParam(description = "User ID (required)", required = true) Long userId,
      @McpToolParam(description = "Include other-people todos; default false", required = false)
          Boolean includeOther) {
    return appService.getTodoCounts(userId, includeOther);
  }
}
