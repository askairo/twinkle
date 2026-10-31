package com.twinkle.common.appservice;

/** 注册由业务入口独占管理的附件模型，禁止旧通用HTTP旁路修改。 */
public interface ProtectedAttachmentModel {
  /**
   * @return 受保护的业务模型
   */
  String model();
}
