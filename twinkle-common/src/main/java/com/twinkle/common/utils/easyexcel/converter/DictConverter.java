package com.twinkle.common.utils.easyexcel.converter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.twinkle.common.annotation.DictKey;
import com.twinkle.common.dict.DictLabelSources;
import com.twinkle.common.utils.easyexcel.ReadConverterExpUtils;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 描述: easyExcel 字典label转换器
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public class DictConverter implements Converter<String> {

  private static final Map<Field, String> FIELD_DICT_TYPE_CACHE = new ConcurrentHashMap<>();

  @Override
  public Class<?> supportJavaTypeKey() {
    return String.class;
  }

  @Override
  public CellDataTypeEnum supportExcelTypeKey() {
    return CellDataTypeEnum.STRING;
  }

  /**
   * @param value 字典编码
   * @param contentProperty 字段和DictKey注解
   * @param globalConfiguration 工作簿配置
   * @return 当前权威缓存中的标签；不额外永久缓存旧标签
   */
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

    // 权威缓存经 DictLabelSource SPI；此处不能永久保留字典更新之前的标签。
    Map<String, String> labelMap = DictLabelSources.getLabelMap(dictType);

    // 3. 转换标签
    String dictLabel = labelMap.getOrDefault(value, value);

    return new WriteCellData<>(StrUtil.isNotEmpty(dictLabel) ? dictLabel : value);
  }

  /**
   * @param cellData 标签或原始编码，允许数值单元格
   * @param contentProperty 字段和DictKey注解
   * @param globalConfiguration 工作簿配置
   * @return 字典编码；未知字符串保留交由业务校验，重复标签拒绝猜测
   */
  @Override
  public String convertToJavaData(
      ReadCellData<?> cellData,
      ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) {
    String value = ReadConverterExpUtils.cellText(cellData);
    if (value == null
        || value.isEmpty()
        || contentProperty == null
        || contentProperty.getField() == null) return value;
    DictKey key = contentProperty.getField().getAnnotation(DictKey.class);
    if (key == null || key.type().isBlank()) return value;
    Map<String, String> labels = DictLabelSources.getLabelMap(key.type());
    var codes =
        labels.entrySet().stream()
            .filter(entry -> value.equals(entry.getValue()))
            .map(Map.Entry::getKey)
            .limit(2)
            .toList();
    if (codes.size() > 1) throw new IllegalArgumentException("字典标签不唯一，请使用唯一标签或修正字典配置");
    return codes.isEmpty() ? value : codes.getFirst();
  }
}
