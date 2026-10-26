package com.twinkle.mcp.tool.system;

import com.twinkle.mcp.appservice.system.SystemDirectoryMcpAppService;
import java.util.List;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Controlled read-only Twinkle user/department/role directory tools for AI. */
@Component
public class SystemDirectoryMcpTools {
  private final SystemDirectoryMcpAppService appService;

  public SystemDirectoryMcpTools(SystemDirectoryMcpAppService appService) {
    this.appService = appService;
  }

  @McpTool(
      name = "search_erp_users",
      description = "Query Twinkle user directory; returns userId, account, nickname, deptId, status.")
  public List<SystemDirectoryMcpAppService.UserDirectoryItem> searchUsers(
      @McpToolParam(description = "User ID, optional", required = false) Long userId,
      @McpToolParam(description = "Account keyword, optional", required = false) String userName,
      @McpToolParam(description = "Nickname keyword, optional", required = false) String nickName,
      @McpToolParam(description = "Department ID, optional", required = false) Long deptId) {
    return appService.searchUsers(userId, userName, nickName, deptId);
  }

  @McpTool(
      name = "list_erp_departments",
      description = "Query Twinkle department directory; returns hierarchy, leader, status.")
  public List<SystemDirectoryMcpAppService.DepartmentDirectoryItem> listDepartments(
      @McpToolParam(description = "Department name keyword, optional", required = false) String keyword,
      @McpToolParam(description = "Parent department ID, optional", required = false) Long parentId) {
    return appService.listDepartments(keyword, parentId);
  }

  @McpTool(
      name = "list_erp_roles",
      description = "Query Twinkle role directory; returns roleId, name, roleKey, status.")
  public List<SystemDirectoryMcpAppService.RoleDirectoryItem> listRoles(
      @McpToolParam(description = "Role name keyword, optional", required = false) String roleName,
      @McpToolParam(description = "Role key keyword, optional", required = false) String roleKey) {
    return appService.listRoles(roleName, roleKey);
  }
}
