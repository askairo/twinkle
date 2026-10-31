package com.twinkle.activiti.constants;

public class ProcessConstants {
  /*申请人节点*/
  public static final String TASK_APPLY_NODE = "task_applicant_node";
  /*申请人*/
  public static final String APPLICANT_ASSIGNEE_VARIABLE = "applicant";
  // 工作流角色
  public static final String DICT_TYPE_WORKFLOW_ROLE = "workflow_role";
  // 任务节点的序号属性名
  public static final String TASK_SN_PROPERTY_NAME = "sn";
  // 是否开启跳过表达式参数key
  public static final String _ACTIVITI_SKIP_EXPRESSION_ENABLED =
      "_ACTIVITI_SKIP_EXPRESSION_ENABLED";
  // 作废节点
  public static final String TASK_INVALID_NODE = "task_invalid_node";
  // 作废节点名称
  public static final String TASK_INVALID_NAME = "作废";
  // 作废节点FormKey
  public static final String TASK_INVALID_FORM_KEY = "20000";

  // skipExpression正则表达式
  public static final String SKIP_EXPRESSION_REGEX =
      "^\\$\\{([a-zA-Z_][a-zA-Z0-9_]*)\\s*==\\s*([a-zA-Z_][a-zA-Z0-9_]*)\\}$";
}
