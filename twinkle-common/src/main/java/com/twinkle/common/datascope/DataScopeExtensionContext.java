package com.twinkle.common.datascope;

/**
 * 数据权限扩展上下文。主站注解不再硬编码行业别名；扩展方可从自定义注解或参数读取。
 *
 * @param permission 权限字符
 * @param deptAlias 部门别名
 * @param userAlias 用户别名
 */
public record DataScopeExtensionContext(String permission, String deptAlias, String userAlias) {}
