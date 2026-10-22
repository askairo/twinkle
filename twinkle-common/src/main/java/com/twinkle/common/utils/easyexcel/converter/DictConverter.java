package com.twinkle.common.utils.easyexcel.converter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.twinkle.common.annotation.DictKey;
import com.twinkle.common.utils.DictUtils;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 描述: easyExcel 字典label转换器
 *
 * <p>创建日期: 2025-11-24
 *
 * @author dingsheng
 */
public class DictConverter implements Converter<String> {

  private static final Map<Field, String> FIELD_DICT_TYPE_CACHE = new ConcurrentHashMap<>();
  private static final Map<String, Map<String, String>> DICT_LABEL_CACHE =
      new ConcurrentHashMap<>();

  @Override
  public Class<?> supportJavaTypeKey() {
    return String.class;
  }

  @Override
  public CellDataTypeEnum supportExcelTypeKey() {
    return CellDataTypeEnum.STRING;
  }

  @Override
  public WriteCellData<?> convertToExcelData(
      String value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
    if (contentProperty == null || contentProperty.getField() == null) {
      return new WriteCellData<>(value);
    }

    // 1. 获取字典类型（使用缓存避免反射性能开销）
    String dictType =
        FIELD_DICT_TYPE_CACHE.computeIfAbsent(
            contentProperty.getField(),
            field ->
                Optional.ofNullable(field.getAnnotation(DictKey.class))
                    .map(DictKey::type)
                    .orElse(""));

    if (StrUtil.isEmpty(dictType) || StrUtil.isEmpty(value)) {
      return new WriteCellData<>(value);
    }

    // 2. 获取字典数据映射（使用缓存避免循环读取 Redis 和解析 JSON）
    Map<String, String> labelMap =
        DICT_LABEL_CACHE.computeIfAbsent(dictType, DictUtils::getLabelMap);

    // 3. 转换标签
    String dictLabel = labelMap.getOrDefault(value, value);

    return new WriteCellData<>(StrUtil.isNotEmpty(dictLabel) ? dictLabel : value);
  }
}

