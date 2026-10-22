package com.twinkle.common.enums;

import cn.hutool.core.util.StrUtil;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/**
 * 是与否枚举
 *
 * @author dingsheng
 * @date 2024/6/28
 */
@Getter
public enum YesNoState {
  EMPTY(-1, "", "空"),
  NO(0, "N", "否"),
  YES(1, "Y", "是");

  private final int code;
  private final String key;
  private final String info;

  YesNoState(int code, String key, String info) {
    this.code = code;
    this.key = key;
    this.info = info;
  }

  public static List<Integer> getCodes() {
    List<Integer> codes = new ArrayList<>();
    for (int i = 0; i < values().length; i++) {
      codes.add(values()[i].getCode());
    }
    return codes;
  }

  public static Integer isYesNo(String key) {
    for (int i = 0; i < values().length; i++) {
      if (values()[i].getKey().equals(key)) {
        return values()[i].getCode();
      }
    }
    return null;
  }

  public static Integer isYesNo(boolean result) {
    if (result) {
      return YES.getCode();
    } else {
      return NO.getCode();
    }
  }

  public static YesNoState getOpposite(String key) {
    if (StrUtil.equals(key, YES.getKey())) {
      return NO;
    } else if (StrUtil.equals(key, NO.getKey())) {
      return YES;
    } else {
      return EMPTY;
    }
  }
}

