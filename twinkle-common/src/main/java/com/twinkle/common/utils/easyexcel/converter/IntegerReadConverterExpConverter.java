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

/** Integer 字段的 readConverterExp 双向转换。 */
public class IntegerReadConverterExpConverter implements Converter<Integer> {

  @Override
  public Class<?> supportJavaTypeKey() {
    return Integer.class;
  }

  @Override
  public CellDataTypeEnum supportExcelTypeKey() {
    return CellDataTypeEnum.STRING;
  }

  @Override
  public WriteCellData<?> convertToExcelData(
      Integer value,
      ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) {
    ReadConverterExp exp = readAnno(contentProperty);
    if (exp == null || value == null) {
      return new WriteCellData<>(value == null ? "" : String.valueOf(value));
    }
    return new WriteCellData<>(
        ReadConverterExpUtils.convertByExp(String.valueOf(value), exp.value(), exp.separator()));
  }

  /**
   * @param cellData 文本或数值单元格
   * @param contentProperty 字段映射注解
   * @param globalConfiguration 工作簿配置
   * @return 整数编码，空白为null；非法值明确拒绝，不静默清空
   */
  @Override
  public Integer convertToJavaData(
      ReadCellData<?> cellData,
      ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) {
    String label = ReadConverterExpUtils.cellText(cellData);
    if (label == null || label.isEmpty()) {
      return null;
    }
    ReadConverterExp exp = readAnno(contentProperty);
    String code =
        exp == null
            ? label
            : ReadConverterExpUtils.reverseByExp(label, exp.value(), exp.separator());
    try {
      return Integer.valueOf(code);
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException("整数编码单元格无法转换，请使用有效编码或模板中的标签", ex);
    }
  }

  private static ReadConverterExp readAnno(ExcelContentProperty contentProperty) {
    if (contentProperty == null || contentProperty.getField() == null) {
      return null;
    }
    Field field = contentProperty.getField();
    return field.getAnnotation(ReadConverterExp.class);
  }
}
