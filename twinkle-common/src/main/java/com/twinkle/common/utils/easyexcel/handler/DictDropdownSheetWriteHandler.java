package com.twinkle.common.utils.easyexcel.handler;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import com.twinkle.common.annotation.DictKey;
import com.twinkle.common.dict.DictLabelSources;
import com.twinkle.common.utils.DictUtils;
import com.twinkle.common.utils.easyexcel.meta.SheetMeta;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;

/** 模板导出 Sheet 处理器：在创建 Sheet 后写入字典下拉校验。 */
public class DictDropdownSheetWriteHandler implements SheetWriteHandler {
  private final Map<String, Map<Integer, String[]>> dropdownsBySheet;

  /**
   * @param sheets 多 sheet 元信息
   */
  public DictDropdownSheetWriteHandler(List<SheetMeta> sheets) {
    this.dropdownsBySheet = resolveDictDropdownsBySheet(sheets);
  }

  @Override
  public void afterSheetCreate(
      WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
    Sheet sheet = writeSheetHolder.getSheet();
    if (sheet == null) {
      return;
    }
    String sheetName =
        StrUtil.blankToDefault(writeSheetHolder.getSheetName(), sheet.getSheetName());
    Map<Integer, String[]> dropdownMap =
        dropdownsBySheet.getOrDefault(sheetName, Collections.emptyMap());
    for (Map.Entry<Integer, String[]> entry : dropdownMap.entrySet()) {
      if (entry.getValue().length == 0) {
        continue;
      }
      addValidation(sheet, entry.getKey(), entry.getValue());
    }
  }

  /**
   * 在指定列添加 Excel 下拉校验。
   *
   * @param sheet 目标 sheet
   * @param column 列索引（0-based）
   * @param labels 下拉候选标签
   */
  private static void addValidation(Sheet sheet, int column, String[] labels) {
    DataValidationHelper helper = sheet.getDataValidationHelper();
    DataValidationConstraint constraint = helper.createExplicitListConstraint(labels);
    // 从第2行开始（跳过表头），覆盖常见导入行数
    CellRangeAddressList regions = new CellRangeAddressList(1, 5000, column, column);
    DataValidation dataValidation = helper.createValidation(constraint, regions);
    if (dataValidation instanceof XSSFDataValidation) {
      dataValidation.setSuppressDropDownArrow(true);
      dataValidation.setShowErrorBox(true);
    } else {
      dataValidation.setSuppressDropDownArrow(false);
    }
    sheet.addValidationData(dataValidation);
  }

  /**
   * 解析多 Sheet 模板中每个 Sheet 的字典下拉配置。
   *
   * @param sheets sheet 元信息
   * @return sheetName -> (columnIndex -> labels)
   */
  private static Map<String, Map<Integer, String[]>> resolveDictDropdownsBySheet(
      List<SheetMeta> sheets) {
    Map<String, Map<Integer, String[]>> result = new LinkedHashMap<>();
    for (SheetMeta sheet : sheets) {
      result.put(sheet.sheetName(), resolveDictDropdowns(sheet.headClass()));
    }
    return result;
  }

  /**
   * 解析表头类中带 {@link DictKey} 注解字段，并转换为“列索引 -> 下拉标签数组”。
   *
   * @param headClass 表头类
   * @return 列索引与下拉标签映射
   */
  private static Map<Integer, String[]> resolveDictDropdowns(Class<?> headClass) {
    Map<Integer, String[]> columnDictLabels = new LinkedHashMap<>();
    List<Field> excelFields =
        Arrays.stream(headClass.getDeclaredFields())
            .filter(field -> field.getAnnotation(ExcelProperty.class) != null)
            .toList();

    int autoIndex = 0;
    for (Field field : excelFields) {
      ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
      int columnIndex = excelProperty.index() >= 0 ? excelProperty.index() : autoIndex;
      if (excelProperty.index() < 0) {
        autoIndex++;
      }

      DictKey dictKey = field.getAnnotation(DictKey.class);
      if (dictKey == null || StrUtil.isBlank(dictKey.type())) {
        continue;
      }

      String labels = DictLabelSources.getDictLabels(dictKey.type());
      if (StrUtil.isBlank(labels)) {
        continue;
      }
      columnDictLabels.put(columnIndex, labels.split(DictUtils.SEPARATOR));
    }
    return columnDictLabels;
  }
}
