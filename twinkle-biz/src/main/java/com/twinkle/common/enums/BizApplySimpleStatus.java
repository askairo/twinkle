package com.twinkle.common.enums;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;

/**
 * 发起人状态枚举
 *
 * <p>简约版（没草稿和重申状态）
 *
 * @author dingsheng
 * @date 2025/6/24
 */
@Getter
public enum BizApplySimpleStatus implements StatusEnum<Integer> {
  PENDING_APPROVAL(2, "待处理"),
  IN_APPROVAL(3, "处理中"),
  APPROVED(4, "处理完成"),
  INVALID(-1, "作废");

  private final int code;
  private final String info;

  BizApplySimpleStatus(int code, String info) {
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
    for (BizApplySimpleStatus bizApplyStatus : BizApplySimpleStatus.values()) {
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
    return Arrays.asList(
        BizApplySimpleStatus.PENDING_APPROVAL.code, BizApplySimpleStatus.IN_APPROVAL.code);
  }

  /**
   * 获取可以作废的节点
   *
   * @return nodeList
   */
  public static List<Integer> getInvalidStatus() {
    return Arrays.asList(
        BizApplySimpleStatus.PENDING_APPROVAL.code,
        BizApplySimpleStatus.IN_APPROVAL.code);
  }
}

