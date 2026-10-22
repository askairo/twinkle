package com.twinkle.common.enums;

import lombok.Getter;

/**
 * 描述: 报价类型枚举
 *
 * <p>创建日期: 2026-04-10
 *
 * @author dingsheng
 */
@Getter
public enum QuoteTypeEnum implements StatusEnum<String> {
  NEW_PRODUCT("new_product", "新品报价"),
  OLD_PRODUCT_INCREASE("old_product_increase", "老品涨价"),
  OLD_PRODUCT_DECREASE("old_product_decrease", "老品降价");

  private final String code;
  private final String info;

  QuoteTypeEnum(String code, String info) {
    this.code = code;
    this.info = info;
  }

  @Override
  public String getCode() {
    return code;
  }

  @Override
  public String getDesc() {
    return info;
  }

  /**
   * 根据code获取枚举
   *
   * @param code 编码
   * @return 枚举对象
   */
  public static QuoteTypeEnum getByCode(String code) {
    if (code == null) {
      return null;
    }
    for (QuoteTypeEnum type : values()) {
      if (type.code.equals(code)) {
        return type;
      }
    }
    return null;
  }

  /**
   * 根据code获取描述
   *
   * @param code 编码
   * @return 描述
   */
  public static String getInfoByCode(String code) {
    QuoteTypeEnum type = getByCode(code);
    return type == null ? null : type.info;
  }
}

