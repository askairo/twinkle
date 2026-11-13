package com.twinkle.common.utils.easyexcel.handler;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.twinkle.common.annotation.ExcelFormula;
import com.twinkle.common.utils.easyexcel.meta.SheetMeta;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellReference;

/** Template handler that writes configured formulas into data rows after headers are created. */
public class FormulaTemplateSheetWriteHandler implements RowWriteHandler {

  private static final Pattern FIELD_TOKEN = Pattern.compile("\\b[A-Za-z_][A-Za-z0-9_]*\\b");

  private final Map<String, SheetFormulaMeta> formulasBySheet;
  private final Set<String> writtenSheets = new LinkedHashSet<>();

  public FormulaTemplateSheetWriteHandler(List<SheetMeta> sheets) {
    this.formulasBySheet = resolveFormulasBySheet(sheets);
  }

  @Override
  public void afterRowDispose(
      WriteSheetHolder writeSheetHolder,
      WriteTableHolder writeTableHolder,
      Row row,
      Integer relativeRowIndex,
      Boolean isHead) {
    if (!Boolean.TRUE.equals(isHead) || row == null) {
      return;
    }
    Sheet sheet = row.getSheet();
    if (sheet == null) {
      return;
    }
    String sheetName = sheet.getSheetName();
    SheetFormulaMeta sheetFormula = formulasBySheet.get(sheetName);
    if (sheetFormula == null || sheetFormula.formulas().isEmpty()) {
      return;
    }
    if (row.getRowNum() < sheetFormula.headerRows() - 1 || !writtenSheets.add(sheetName)) {
      return;
    }
    writeFormulas(sheet, sheetFormula.formulas());
    sheet.getWorkbook().setForceFormulaRecalculation(true);
  }

  private static void writeFormulas(Sheet sheet, List<FormulaMeta> formulas) {
    int firstRowIndex =
        formulas.stream().mapToInt(formula -> formula.firstDataRow() - 1).min().orElse(0);
    int lastRowIndex =
        formulas.stream()
            .mapToInt(formula -> formula.firstDataRow() + formula.maxRows() - 2)
            .max()
            .orElse(firstRowIndex);
    for (int rowIndex = firstRowIndex; rowIndex <= lastRowIndex; rowIndex++) {
      Row row = sheet.getRow(rowIndex);
      if (row == null) {
        row = sheet.createRow(rowIndex);
      }
      writeRowFormulas(row, formulas);
    }
  }

  private static void writeRowFormulas(Row row, List<FormulaMeta> formulas) {
    for (FormulaMeta formula : formulas) {
      int firstRowIndex = formula.firstDataRow() - 1;
      int lastRowIndex = firstRowIndex + formula.maxRows() - 1;
      int rowIndex = row.getRowNum();
      if (rowIndex < firstRowIndex || rowIndex > lastRowIndex) {
        continue;
      }
      Cell cell = row.getCell(formula.columnIndex());
      if (cell == null) {
        cell = row.createCell(formula.columnIndex());
      }
      cell.setCellFormula(
          toRowFormula(
              formula.expression(),
              formula.fieldColumns(),
              formula.referenceFields(),
              rowIndex + 1));
    }
  }

  private static String toRowFormula(
      String expression,
      Map<String, Integer> fieldColumns,
      Set<String> referenceFields,
      int rowNumber) {
    Matcher matcher = FIELD_TOKEN.matcher(expression);
    StringBuffer formula = new StringBuffer();
    while (matcher.find()) {
      String token = matcher.group();
      Integer columnIndex = fieldColumns.get(token);
      if (columnIndex == null) {
        continue;
      }
      String cellRef = CellReference.convertNumToColString(columnIndex) + rowNumber;
      matcher.appendReplacement(formula, Matcher.quoteReplacement(cellRef));
    }
    matcher.appendTail(formula);
    String rowFormula = stripEquals(formula.toString());
    String blankCheck = toBlankCheck(referenceFields, fieldColumns, rowNumber);
    if (blankCheck.isEmpty()) {
      return rowFormula;
    }
    return "IF(OR(" + blankCheck + "),\"\",(" + rowFormula + "))";
  }

  private static String toBlankCheck(
      Set<String> referenceFields, Map<String, Integer> fieldColumns, int rowNumber) {
    List<String> checks = new ArrayList<>();
    for (String referenceField : referenceFields) {
      Integer columnIndex = fieldColumns.get(referenceField);
      if (columnIndex == null) {
        continue;
      }
      checks.add(CellReference.convertNumToColString(columnIndex) + rowNumber + "=\"\"");
    }
    return String.join(",", checks);
  }

  private static String stripEquals(String formula) {
    String trimmed = formula == null ? "" : formula.trim();
    return trimmed.startsWith("=") ? trimmed.substring(1) : trimmed;
  }

  private static Map<String, SheetFormulaMeta> resolveFormulasBySheet(List<SheetMeta> sheets) {
    Map<String, SheetFormulaMeta> result = new LinkedHashMap<>();
    for (SheetMeta sheet : sheets) {
      result.put(sheet.sheetName(), resolveFormulas(sheet.headClass()));
    }
    return result;
  }

  private static SheetFormulaMeta resolveFormulas(Class<?> headClass) {
    List<Field> excelFields =
        Arrays.stream(headClass.getDeclaredFields())
            .filter(field -> field.getAnnotation(ExcelProperty.class) != null)
            .toList();
    if (excelFields.isEmpty()) {
      return new SheetFormulaMeta(1, Collections.emptyList());
    }

    Map<String, Integer> fieldColumns = resolveFieldColumns(excelFields);
    int headerRows = resolveHeaderRows(excelFields);
    int firstDataRow = headerRows + 1;
    List<FormulaMeta> formulas = new ArrayList<>();
    for (Field field : excelFields) {
      ExcelFormula formula = field.getAnnotation(ExcelFormula.class);
      if (formula == null || isBlank(formula.value()) || formula.maxRows() <= 0) {
        continue;
      }
      Integer columnIndex = fieldColumns.get(field.getName());
      if (columnIndex == null) {
        continue;
      }
      formulas.add(
          new FormulaMeta(
              columnIndex,
              stripEquals(formula.value()),
              fieldColumns,
              resolveReferenceFields(formula.value(), fieldColumns),
              formula.firstDataRow() > 0 ? formula.firstDataRow() : firstDataRow,
              formula.maxRows()));
    }
    return new SheetFormulaMeta(headerRows, formulas);
  }

  private static Map<String, Integer> resolveFieldColumns(List<Field> excelFields) {
    Map<String, Integer> fieldColumns = new HashMap<>();
    Map<Integer, Boolean> usedColumns = new HashMap<>();
    int autoIndex = 0;
    for (Field field : excelFields) {
      ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
      int columnIndex = excelProperty.index();
      if (columnIndex < 0) {
        while (usedColumns.containsKey(autoIndex)) {
          autoIndex++;
        }
        columnIndex = autoIndex++;
      }
      usedColumns.put(columnIndex, Boolean.TRUE);
      fieldColumns.put(field.getName(), columnIndex);
    }
    return fieldColumns;
  }

  private static Set<String> resolveReferenceFields(
      String expression, Map<String, Integer> fieldColumns) {
    Set<String> referenceFields = new LinkedHashSet<>();
    Matcher matcher = FIELD_TOKEN.matcher(expression);
    while (matcher.find()) {
      String token = matcher.group();
      if (fieldColumns.containsKey(token)) {
        referenceFields.add(token);
      }
    }
    return referenceFields;
  }

  private static int resolveHeaderRows(List<Field> excelFields) {
    int headerRows = 1;
    for (Field field : excelFields) {
      ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
      headerRows = Math.max(headerRows, excelProperty.value().length);
    }
    return headerRows;
  }

  private static boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }

  private record FormulaMeta(
      int columnIndex,
      String expression,
      Map<String, Integer> fieldColumns,
      Set<String> referenceFields,
      int firstDataRow,
      int maxRows) {}

  private record SheetFormulaMeta(int headerRows, List<FormulaMeta> formulas) {}
}
