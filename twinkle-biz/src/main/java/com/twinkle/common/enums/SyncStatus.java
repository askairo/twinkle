package com.twinkle.common.enums;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;

/**
 * 同步状态
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Getter
public enum SyncStatus {
  WAITING_SYNC(0, "待同步"),
  SYNC_SUCCESS(1, "同步成功"),
  SYNC_ING(3, "同步中"),
  SYNC_LABEL(5, "已经同步面单"),
  SYNC_FAIL(9, "同步失败");

  private final int code;
  private final String info;

  SyncStatus(int code, String info) {
    this.code = code;
    this.info = info;
  }

  public static String getInfoByCode(int code) {
    for (SyncStatus bizApplyStatus : SyncStatus.values()) {
      if (bizApplyStatus.getCode() == code) {
        return bizApplyStatus.getInfo();
      }
    }
    return null;
  }

  public static List<Integer> needSyncStatus() {
    return Arrays.asList(WAITING_SYNC.code, SYNC_FAIL.code);
  }
}

