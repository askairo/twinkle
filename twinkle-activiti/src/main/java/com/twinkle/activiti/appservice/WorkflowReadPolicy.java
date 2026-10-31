package com.twinkle.activiti.appservice;

/** 业务显式提供流程读范围；未注册业务保持原参与者规则。 */
public interface WorkflowReadPolicy {
  /**
   * @return 此策略唯一保护的业务模型
   */
  String model();

  /**
   * @param businessId 业务主键 @return 当前认证用户是否可读该业务及流程
   */
  boolean canRead(Long businessId);
}
