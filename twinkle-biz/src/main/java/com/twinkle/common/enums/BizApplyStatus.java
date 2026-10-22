package com.twinkle.common.enums;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;

/**
 * 发起人状态枚举
 *
 * @author dingsheng
 * @date 2024/6/27
 */
@Getter
public enum BizApplyStatus implements StatusEnum<Integer> {
  DRAFT(0, "草稿箱"),
  TO_BE_REITERATED(1, "待重申"),
  PENDING_APPROVAL(2, "待审批"),
  IN_APPROVAL(3, "审批中"),
  APPROVED(4, "审批完成"),
  INVALID(-1, "作废");

  private final int code;
  private final String info;

  BizApplyStatus(int code, String info) {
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
    for (BizApplyStatus bizApplyStatus : BizApplyStatus.values()) {
      if (bizApplyStatus.getCode() == code) {
        return bizApplyStatus.getInfo();
      }
    }
    return null;
  }

  /**
   * 获取可以审批的节点
   *
   * @return nodeList
   */
  public static List<Integer> getApprovalStatus() {
    return Arrays.asList(BizApplyStatus.PENDING_APPROVAL.code, BizApplyStatus.IN_APPROVAL.code);
  }

  /**
   * 获取可以修改的节点
   *
   * @return nodeList
   */
  public static List<Integer> getUpdateStatus() {
    return Arrays.asList(BizApplyStatus.TO_BE_REITERATED.code, BizApplyStatus.DRAFT.code);
  }

  /**
   * 获取可以作废的节点
   *
   * @return nodeList
   */
  public static List<Integer> getInvalidStatus() {
    return Arrays.asList(
        BizApplyStatus.TO_BE_REITERATED.code,
        BizApplyStatus.PENDING_APPROVAL.code,
        BizApplyStatus.IN_APPROVAL.code);
  }
}

