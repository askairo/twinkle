package com.twinkle.common.enums;

import lombok.Getter;

/** Twinkle 业务示例注册信息；新增业务按同一契约扩展。 */
@Getter
public enum BizTypeEnum {
  APPLICATION(10, "application", "通用申请", "twinkleApplication", "Twinkle 通用申请", "biz_application"),
  EXAMPLE(20, "example", "业务功能示例", "twinkleBizExampleOnboarding", "Twinkle 业务功能示例", "biz_example");

  private final int sn;
  private final String key;
  private final String name;
  private final String flowKey;
  private final String flowName;
  private final String model;

  /**
   * 定义业务与流程的对应关系。
   *
   * @param sn 展示顺序
   * @param key 语义标识
   * @param name 业务名称
   * @param flowKey 流程定义标识
   * @param flowName 流程名称
   * @param model 业务模型
   */
  BizTypeEnum(int sn, String key, String name, String flowKey, String flowName, String model) {
    this.sn = sn;
    this.key = key;
    this.name = name;
    this.flowKey = flowKey;
    this.flowName = flowName;
    this.model = model;
  }
}
