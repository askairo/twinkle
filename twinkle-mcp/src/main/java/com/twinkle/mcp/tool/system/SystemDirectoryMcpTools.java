package com.twinkle.mcp.tool.system;

import com.twinkle.mcp.security.McpCaller;
import com.twinkle.system.appservice.DirectoryQueryAppService;
import com.twinkle.system.domain.vo.DirectoryViews.*;
import java.util.List;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 目录工具只调用系统模块公开AppService；名称保留已交付客户端协议。 */
@Component
@ConditionalOnProperty(name = "spring.ai.mcp.server.enabled", havingValue = "true")
public class SystemDirectoryMcpTools {
  private final DirectoryQueryAppService appService;
  private final McpCaller caller;

  /**
   * @param appService 系统模块受权目录入口
   * @param caller 每次HTTP请求的主体桥接器
   */
  public SystemDirectoryMcpTools(DirectoryQueryAppService appService, McpCaller caller) {
    this.appService = appService;
    this.caller = caller;
  }

  /**
   * @param context SDK提供的可信请求上下文，不属于工具JSON参数
   * @param userId 可选精确用户ID
   * @param userName 可选账号关键词
   * @param nickName 可选昵称关键词
   * @param deptId 可选部门ID
   * @return 权限/数据范围内前100个最小用户目录项
   */
  @McpTool(
      name = "search_erp_users",
      description =
          "Read at most 100 users in existing system:user:list permission and data scope; no credentials or contact information.")
  public List<UserItem> searchUsers(
      McpSyncRequestContext context,
      @McpToolParam(description = "User ID, optional", required = false) Long userId,
      @McpToolParam(description = "Account keyword, max 64 chars", required = false)
          String userName,
      @McpToolParam(description = "Nickname keyword, max 64 chars", required = false)
          String nickName,
      @McpToolParam(description = "Department ID, optional", required = false) Long deptId) {
    return caller.invoke(
        context,
        "system:user:list",
        () -> appService.searchUsers(userId, userName, nickName, deptId));
  }

  /**
   * @param context SDK可信请求上下文
   * @param keyword 可选部门名称关键词
   * @param parentId 可选父部门ID
   * @return 前100个有权部门，结果不承诺完整树
   */
  @McpTool(
      name = "list_erp_departments",
      description =
          "Read at most 100 departments with system:dept:list and existing data scope; not necessarily a complete tree.")
  public List<DepartmentItem> listDepartments(
      McpSyncRequestContext context,
      @McpToolParam(description = "Department keyword, max 64 chars", required = false)
          String keyword,
      @McpToolParam(description = "Parent department ID, optional", required = false)
          Long parentId) {
    return caller.invoke(
        context, "system:dept:list", () -> appService.listDepartments(keyword, parentId));
  }

  /**
   * @param context SDK可信请求上下文
   * @param roleName 可选角色名称关键词
   * @param roleKey 可选角色标识
   * @return 前100个有权角色，不含权限集合
   */
  @McpTool(
      name = "list_erp_roles",
      description =
          "Read at most 100 roles with system:role:list and existing data scope; excludes permission lists.")
  public List<RoleItem> listRoles(
      McpSyncRequestContext context,
      @McpToolParam(description = "Role name, max 64 chars", required = false) String roleName,
      @McpToolParam(description = "Role key, max 64 chars", required = false) String roleKey) {
    return caller.invoke(
        context, "system:role:list", () -> appService.listRoles(roleName, roleKey));
  }
}
