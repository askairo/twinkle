package com.twinkle.common.dict;

import com.twinkle.common.utils.DictUtils;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/** 主站默认字典源：委托既有 {@link DictUtils} Redis/SysDict 缓存。应用可替换 {@link DictLabelSource} Bean。 */
@Component
@ConditionalOnMissingBean(DictLabelSource.class)
public class DefaultDictLabelSource implements DictLabelSource {

  /**
   * @param dictType 字典类型
   * @return value→label
   */
  @Override
  public Map<String, String> getLabelMap(String dictType) {
    return DictUtils.getLabelMap(dictType);
  }

  /**
   * @param dictType 字典类型
   * @return 逗号分隔标签
   */
  @Override
  public String getDictLabels(String dictType) {
    return DictUtils.getDictLabels(dictType);
  }
}
