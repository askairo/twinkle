package com.twinkle.common.dict;

import java.util.Map;

/** 字典标签查询 SPI。Excel 转换与下拉只依赖此接口，不直连 SysDict 缓存实现。 */
public interface DictLabelSource {

  /**
   * @param dictType 字典类型
   * @return value→label；未知类型返回空 Map，不得返回 null
   */
  Map<String, String> getLabelMap(String dictType);

  /**
   * @param dictType 字典类型
   * @return 逗号分隔的标签列表；未知类型返回空串
   */
  String getDictLabels(String dictType);
}
