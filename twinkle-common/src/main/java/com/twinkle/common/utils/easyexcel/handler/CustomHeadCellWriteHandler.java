package com.twinkle.common.utils.easyexcel.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import java.util.List;
import org.apache.poi.ss.usermodel.*;

public class CustomHeadCellWriteHandler implements CellWriteHandler {

  private CellStyle headStyle;
  private CellStyle contentStyle;

  @Override
  public void afterCellDispose(
      WriteSheetHolder writeSheetHolder,
      WriteTableHolder writeTableHolder,
      List<WriteCellData<?>> cellDataList,
      Cell cell,
      Head head,
      Integer relativeRowIndex,
      Boolean isHead) {

    Workbook workbook = writeSheetHolder.getSheet().getWorkbook();

    if (Boolean.TRUE.equals(isHead)) {
      // 设置列宽 (仅表头设置一次即可，避免每行都设置导致耗时大)
      writeSheetHolder.getSheet().setColumnWidth(cell.getColumnIndex(), 14 * 256);
      
      // 缓存表头样式
      if (headStyle == null) {
        headStyle = createHeadStyle(workbook);
      }
      cell.setCellStyle(headStyle);
    }
  }

  /**
   * 创建表头样式
   *
   * @param workbook 工作簿对象
   * @return 表头样式
   */
  private CellStyle createHeadStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    Font font = workbook.createFont();

    // 设置居中对齐
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setVerticalAlignment(VerticalAlignment.CENTER);

    // 禁止自动换行
    style.setWrapText(false);

    // 设置背景色
    style.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.index);
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

    // 设置字体
    font.setFontName("Arial");
    font.setFontHeightInPoints((short) 10);
    font.setBold(true);
    font.setColor(IndexedColors.WHITE.index);

    style.setFont(font);
    return style;
  }

  /**
   * 创建内容样式
   *
   * <p>内容格式暂时不用，使用默认的
   *
   * @param workbook 工作簿对象
   * @return 内容样式
   */
  private CellStyle createContentStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    Font font = workbook.createFont();

    style.setAlignment(HorizontalAlignment.CENTER);
    style.setVerticalAlignment(VerticalAlignment.CENTER);
    style.setWrapText(false);

    style.setFillForegroundColor(IndexedColors.WHITE.index);
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

    font.setFontName("Arial");
    font.setFontHeightInPoints((short) 10);
    font.setBold(false);
    font.setColor(IndexedColors.BLACK.index);

    style.setFont(font);
    return style;
  }
}

