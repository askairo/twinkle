package com.twinkle.common.enums;

import lombok.Getter;

/**
 * 审批人状态枚举
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Getter
public enum BizApproveStatus implements StatusEnum<Integer> {
  PENDING_APPROVAL(0, "待审批"),
  APPROVED(1, "已审批");

  private final int code;
  private final String info;

  BizApproveStatus(int code, String info) {
    this.code = code;
    this.info = info;
  }

  @Override
  public Integer getCode() {
    return code;
  }

  @Override
  public String getDesc() {
    return info;
  }

  public static String getInfoByCode(int code) {
    for (BizApproveStatus bizApproveStatus : BizApproveStatus.values()) {
      if (bizApproveStatus.getCode() == code) {
        return bizApproveStatus.getInfo();
      }
    }
    return null;
  }

  public static String getInfoByInfo(int code) {
    if (code > 1 && code < 4) {
      return PENDING_APPROVAL.getInfo();
    }
    if (code > 2) {
      return APPROVED.getInfo();
    }
    return null;
  }

  /**
   * 通过NpdFlowStatus 给NpdApproveStatus定义值 规则是NpdFlowStatus.code >0 && <6 则NpdApproveStatus.code =0 ,
   * 否则等于1，前提是大于0
   *
   * @param flowStatus 流程状态
   * @return NpdApproveStatus.code
   */
  public static int getCodeByFlowStatus(int flowStatus) {
    if (flowStatus > 0 && flowStatus < 6) {
      return 0;
    } else {
      return 1;
    }
  }
}
