package com.twinkle.common.dict;

import com.twinkle.common.utils.DictUtils;
import com.twinkle.common.utils.spring.SpringUtils;
import java.util.Collections;
import java.util.Map;

/** 解析字典 SPI；无 Bean 时回退 {@link DictUtils}，便于单测 mock。 */
public final class DictLabelSources {
  private DictLabelSources() {}

  /**
   * @param dictType 字典类型
   * @return value→label，永不返回 null
   */
  public static Map<String, String> getLabelMap(String dictType) {
    DictLabelSource source = resolve();
    if (source != null) {
      Map<String, String> map = source.getLabelMap(dictType);
      return map == null ? Collections.emptyMap() : map;
    }
    Map<String, String> fallback = DictUtils.getLabelMap(dictType);
    return fallback == null ? Collections.emptyMap() : fallback;
  }

  /**
   * @param dictType 字典类型
   * @return 逗号分隔标签
   */
  public static String getDictLabels(String dictType) {
    DictLabelSource source = resolve();
    if (source != null) {
      String labels = source.getDictLabels(dictType);
      return labels == null ? "" : labels;
    }
    String fallback = DictUtils.getDictLabels(dictType);
    return fallback == null ? "" : fallback;
  }

  private static DictLabelSource resolve() {
    try {
      return SpringUtils.getBean(DictLabelSource.class);
    } catch (Exception ignored) {
      return null;
    }
  }
}
