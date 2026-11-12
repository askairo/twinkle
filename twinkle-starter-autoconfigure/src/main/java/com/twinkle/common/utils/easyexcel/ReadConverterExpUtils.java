package com.twinkle.common.utils.easyexcel;

import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.ReadCellData;
import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** readConverterExp 双向转换工具。不依赖主站工具类。 */
public final class ReadConverterExpUtils {

  private ReadConverterExpUtils() {}

  /**
   * @param cellData 文本/数值或空单元格
   * @return 无精度丢失的单元格文本，空白为null；其他类型拒绝
   */
  public static String cellText(ReadCellData<?> cellData) {
    if (cellData == null
        || cellData.getType() == null
        || cellData.getType() == CellDataTypeEnum.EMPTY) return null;
    if (cellData.getType() == CellDataTypeEnum.NUMBER) {
      return cellData.getNumberValue().stripTrailingZeros().toPlainString();
    }
    if (cellData.getType() == CellDataTypeEnum.STRING
        || cellData.getType() == CellDataTypeEnum.DIRECT_STRING) {
      return cellData.getStringValue();
    }
    throw new IllegalArgumentException("编码单元格必须为文本或数值");
  }

  /**
   * @param propertyValue 编码或多选编码
   * @param converterExp 编码与标签映射
   * @param separator 字面量多选分隔符
   * @return 对应标签，保留未知值与空段
   */
  public static String convertByExp(String propertyValue, String converterExp, String separator) {
    if (isEmpty(propertyValue) || isEmpty(converterExp)) {
      return propertyValue;
    }
    String[] convertSource = converterExp.split(",");
    if (!isEmpty(separator) && propertyValue.contains(separator)) {
      return Arrays.stream(propertyValue.split(Pattern.quote(separator), -1))
          .map(value -> lookupLabel(value, convertSource))
          .collect(Collectors.joining(separator));
    }
    return lookupLabel(propertyValue, convertSource);
  }

  /**
   * @param propertyValue 标签或多选标签
   * @param converterExp 编码与标签映射
   * @param separator 字面量多选分隔符
   * @return 对应编码，保留未知值与空段
   */
  public static String reverseByExp(String propertyValue, String converterExp, String separator) {
    if (isEmpty(propertyValue) || isEmpty(converterExp)) {
      return propertyValue;
    }
    String[] convertSource = converterExp.split(",");
    if (!isEmpty(separator) && propertyValue.contains(separator)) {
      return Arrays.stream(propertyValue.split(Pattern.quote(separator), -1))
          .map(value -> lookupCode(value, convertSource))
          .collect(Collectors.joining(separator));
    }
    return lookupCode(propertyValue, convertSource);
  }

  private static boolean isEmpty(String value) {
    return value == null || value.isEmpty();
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
