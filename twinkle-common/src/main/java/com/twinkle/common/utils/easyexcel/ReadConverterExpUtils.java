package com.twinkle.common.utils.easyexcel;

import cn.hutool.core.util.StrUtil;

/** readConverterExp 双向转换工具。 */
public final class ReadConverterExpUtils {

  private ReadConverterExpUtils() {}

  /** 编码转标签：0 -> 正常 */
  public static String convertByExp(String propertyValue, String converterExp, String separator) {
    if (StrUtil.isEmpty(propertyValue) || StrUtil.isEmpty(converterExp)) {
      return propertyValue;
    }
    String[] convertSource = converterExp.split(",");
    if (StrUtil.isNotEmpty(separator) && propertyValue.contains(separator)) {
      StringBuilder propertyString = new StringBuilder();
      for (String value : propertyValue.split(java.util.regex.Pattern.quote(separator))) {
        propertyString.append(lookupLabel(value, convertSource)).append(separator);
      }
      String result = propertyString.toString();
      return result.substring(0, result.length() - separator.length());
    }
    return lookupLabel(propertyValue, convertSource);
  }

  /** 标签转编码：正常 -> 0 */
  public static String reverseByExp(String propertyValue, String converterExp, String separator) {
    if (StrUtil.isEmpty(propertyValue) || StrUtil.isEmpty(converterExp)) {
      return propertyValue;
    }
    String[] convertSource = converterExp.split(",");
    if (StrUtil.isNotEmpty(separator) && propertyValue.contains(separator)) {
      StringBuilder propertyString = new StringBuilder();
      for (String value : propertyValue.split(java.util.regex.Pattern.quote(separator))) {
        propertyString.append(lookupCode(value, convertSource)).append(separator);
      }
      String result = propertyString.toString();
      return result.substring(0, result.length() - separator.length());
    }
    return lookupCode(propertyValue, convertSource);
  }

  private static String lookupLabel(String code, String[] convertSource) {
    for (String item : convertSource) {
      String[] itemArray = item.split("=", 2);
      if (itemArray.length == 2 && itemArray[0].equals(code)) {
        return itemArray[1];
      }
    }
    return code;
  }

  private static String lookupCode(String label, String[] convertSource) {
    for (String item : convertSource) {
      String[] itemArray = item.split("=", 2);
      if (itemArray.length == 2 && itemArray[1].equals(label)) {
        return itemArray[0];
      }
    }
    return label;
  }
}
