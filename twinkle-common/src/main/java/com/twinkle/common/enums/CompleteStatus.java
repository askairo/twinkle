package com.twinkle.common.enums;

import lombok.Getter;

/**
 * 描述: 完成枚举
 *
 * <p>创建日期: 2025/07/01
 *
 * @author dingsheng
 */
@Getter
public enum CompleteStatus {
  NOT_COMPLETED(0, "未完成"),
  COMPLETED(1, "已完成");

  private final int code;
  private final String info;

  CompleteStatus(int code, String info) {
    this.code = code;
    this.info = info;
  }

  public static String getInfo(int code) {
    for (CompleteStatus value : values()) {
      if (value.code == code) {
        return value.getInfo();
      }
    }
    return null;
  }
}

