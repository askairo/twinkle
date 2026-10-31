package com.twinkle.activiti.constants;

import lombok.Getter;

/** 审批进度状态 */
@Getter
public enum ProcessProgressStatus {
  PENDING_APPROVAL("0", "待审批"),
  APPROVED("1", "已审批"),
  IN_APPROVAL("3", "审批中"),
  JUMP("9", "跳过");

  private final String code;
  private final String info;

  ProcessProgressStatus(String code, String info) {
    this.code = code;
    this.info = info;
  }

  public static ProcessProgressStatus computeStatus(
      int computeTaskSn, int currentTaskSn, boolean isHasRecord) {
    if (isHasRecord) return ProcessProgressStatus.APPROVED;
    if (computeTaskSn == currentTaskSn) return ProcessProgressStatus.IN_APPROVAL;
    if (computeTaskSn > currentTaskSn) return ProcessProgressStatus.PENDING_APPROVAL;
    return ProcessProgressStatus.JUMP;
  }
}
