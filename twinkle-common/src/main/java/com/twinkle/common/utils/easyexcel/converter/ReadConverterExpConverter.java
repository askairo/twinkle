package com.twinkle.common.utils.easyexcel.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.twinkle.common.annotation.ReadConverterExp;
import com.twinkle.common.utils.easyexcel.ReadConverterExpUtils;
import java.lang.reflect.Field;

/** String 字段的 readConverterExp 双向转换。 */
public class ReadConverterExpConverter implements Converter<String> {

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
    ReadConverterExp exp = readAnno(contentProperty);
    if (exp == null || value == null) {
      return new WriteCellData<>(value == null ? "" : value);
    }
    return new WriteCellData<>(
        ReadConverterExpUtils.convertByExp(value, exp.value(), exp.separator()));
  }

  /**
   * @param cellData 文本或数值单元格
   * @param contentProperty 字段映射注解
   * @param globalConfiguration 工作簿配置
   * @return 编码，空白为null；未知编码原样保留
   */
  @Override
  public String convertToJavaData(
      ReadCellData<?> cellData,
      ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) {
    String label = ReadConverterExpUtils.cellText(cellData);
    ReadConverterExp exp = readAnno(contentProperty);
    if (exp == null || label == null) {
      return label;
    }
    return ReadConverterExpUtils.reverseByExp(label, exp.value(), exp.separator());
  }

  private static ReadConverterExp readAnno(ExcelContentProperty contentProperty) {
    if (contentProperty == null || contentProperty.getField() == null) {
      return null;
    }
    Field field = contentProperty.getField();
    return field.getAnnotation(ReadConverterExp.class);
  }
}
