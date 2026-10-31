package com.twinkle.common.utils.easyexcel.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/** Integer字典字段的类型安全适配，不把标签字符串写进Integer属性。 */
public class IntegerDictConverter implements Converter<Integer> {
  private final DictConverter strings = new DictConverter();

  /**
   * @return Integer字段类型
   */
  @Override
  public Class<?> supportJavaTypeKey() {
    return Integer.class;
  }

  /**
   * @return 文本标签类型；显式字段转换也支持数字单元格
   */
  @Override
  public CellDataTypeEnum supportExcelTypeKey() {
    return CellDataTypeEnum.STRING;
  }

  /**
   * @param value 整数编码
   * @param property 字段字典注解
   * @param config 工作簿配置
   * @return 标签或空单元格
   */
  @Override
  public WriteCellData<?> convertToExcelData(
      Integer value, ExcelContentProperty property, GlobalConfiguration config) {
    return strings.convertToExcelData(value == null ? "" : String.valueOf(value), property, config);
  }

  /**
   * @param value 标签、数值或空白单元格
   * @param property 字段字典注解
   * @param config 工作簿配置
   * @return 整数编码；非法标签/非整数明确拒绝
   */
  @Override
  public Integer convertToJavaData(
      ReadCellData<?> value, ExcelContentProperty property, GlobalConfiguration config) {
    String code = strings.convertToJavaData(value, property, config);
    if (code == null || code.isEmpty()) return null;
    try {
      return Integer.valueOf(code);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("字典编码必须为有效整数", e);
    }
  }
}
