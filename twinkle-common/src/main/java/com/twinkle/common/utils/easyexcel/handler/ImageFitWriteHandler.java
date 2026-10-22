package com.twinkle.common.utils.easyexcel.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

/**
 * 描述: EasyExcel 图片适应处理器 用于在写入图片时确保单元格有合适的尺寸，防止图片被挤压
 *
 * @author dingsheng
 */
public class ImageFitWriteHandler implements CellWriteHandler, RowWriteHandler {

  // 图片列的默认行高（单位：像素）
  private double imageRowHeight = 30.0;
  // 图片列的默认列宽（单位：像素）
  private double imageColumnWidth = 30.0;

  public ImageFitWriteHandler() {}

  public ImageFitWriteHandler(double imageRowHeight, double imageColumnWidth) {
    this.imageRowHeight = imageRowHeight;
    this.imageColumnWidth = imageColumnWidth;
  }

  @Override
  public void afterCellDispose(
      WriteSheetHolder writeSheetHolder,
      WriteTableHolder writeTableHolder,
      List<WriteCellData<?>> cellDataList,
      Cell cell,
      Head head,
      Integer relativeRowIndex,
      Boolean isHead) {
    if (Boolean.TRUE.equals(isHead)) {
      return; // 表头处理由其他处理器负责
    }

    // 检查是否是图片数据
    if (isImageData(cellDataList)) {
      Sheet sheet = writeSheetHolder.getSheet();

      // 设置列宽
      int columnIndex = cell.getColumnIndex();
      sheet.setColumnWidth(columnIndex, (int) (imageColumnWidth * 256));
    }
  }

  @Override
  public void afterRowDispose(
      WriteSheetHolder writeSheetHolder,
      WriteTableHolder writeTableHolder,
      Row row,
      Integer relativeRowIndex,
      Boolean isHead) {
    if (Boolean.TRUE.equals(isHead)) {
      return; // 表头处理由其他处理器负责
    }

    // 设置一个合理的默认行高，以适应可能的图片
    // 这对于确保包含图片的行有合适的高度很重要
    row.setHeightInPoints((short) imageRowHeight);
  }

  /**
   * 判断单元格数据是否为图片数据
   *
   * @param cellDataList 单元格数据列表
   * @return 是否为图片数据
   */
  private boolean isImageData(List<WriteCellData<?>> cellDataList) {
    if (cellDataList == null || cellDataList.isEmpty()) {
      return false;
    }

    for (WriteCellData<?> cellData : cellDataList) {
      // 检查数据是否为字节数组（图片数据）
      if (cellData.getData() instanceof byte[] && ((byte[]) cellData.getData()).length > 0) {
        // 判断是否为图片格式的字节数组（简单判断前几个字节是否为图片格式标识）
        byte[] data = (byte[]) cellData.getData();
        if (data.length >= 4) {
          // JPEG: 0xFFD8
          if (data[0] == (byte) 0xFF && data[1] == (byte) 0xD8) {
            return true;
          }
          // PNG: 89 50 4E 47
          if (data[0] == (byte) 0x89 && data[1] == 0x50 && data[2] == 0x4E && data[3] == 0x47) {
            return true;
          }
          // GIF: 47 49 46 38
          if (data[0] == (byte) 0x47 && data[1] == 0x49 && data[2] == 0x46 && data[3] == 0x38) {
            return true;
          }
          // BMP: 42 4D
          if (data[0] == (byte) 0x42 && data[1] == 0x4D && data.length >= 2) {
            return true;
          }
        }
      }
    }
    return false;
  }
}

