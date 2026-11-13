package com.twinkle.common.utils.easyexcel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.handler.WriteHandler;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.twinkle.common.utils.easyexcel.handler.CustomHeadCellWriteHandler;
import com.twinkle.common.utils.easyexcel.handler.FormulaTemplateSheetWriteHandler;
import com.twinkle.common.utils.easyexcel.meta.SheetData;
import com.twinkle.common.utils.easyexcel.meta.SheetMeta;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/** EasyExcel 纯工具。不绑定字典缓存或系统实体；字典下拉等应用侧处理器经额外 {@link WriteHandler} 注入。 */
public final class EasyExcelUtil {

  private EasyExcelUtil() {}

  /**
   * 导出 Excel（单 Sheet）
   *
   * @param response Http 响应对象
   * @param fileName 文件名（不含后缀）
   * @param dataList 导出数据
   * @param clazz 实体类 Class
   */
  public static <T> void export(
      HttpServletResponse response, String fileName, List<T> dataList, Class<T> clazz)
      throws IOException {

    setAttachmentResponseHeader(response, String.format("%s_%s.xlsx", fileName, dateTimeNow()));

    EasyExcel.write(response.getOutputStream(), clazz)
        .registerWriteHandler(new CustomHeadCellWriteHandler())
        .sheet(fileName)
        .doWrite(dataList);
  }

  /**
   * 导出 Excel 到 OutputStream（适用于 OSS 上传等场景）
   *
   * @param fileName 文件名（不含后缀）
   * @param dataList 导出数据
   * @param clazz 实体类 Class
   */
  public static <T> byte[] exportToStream(String fileName, List<T> dataList, Class<T> clazz)
      throws IOException {

    String sheet = sheetNameFromFileName(fileName);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    EasyExcel.write(outputStream, clazz)
        .registerWriteHandler(new CustomHeadCellWriteHandler())
        .sheet(sheet)
        .doWrite(dataList);
    return outputStream.toByteArray();
  }

  /**
   * 以 SAX 流式写入模式将数据写入指定的 OutputStream（不负责关闭流）
   *
   * <p>本方法释放ExcelWriter资源；目标流仍由调用方关闭，可用于管道流。
   *
   * @param outputStream 输出流（如 PipedOutputStream）
   * @param sheetName Sheet 名称
   * @param dataList 数据列表
   * @param clazz 实体类 Class
   */
  public static <T> void exportToStream(
      OutputStream outputStream, String sheetName, List<T> dataList, Class<T> clazz)
      throws IOException {

    try (ExcelWriter excelWriter =
        EasyExcel.write(outputStream, clazz)
            .autoCloseStream(false)
            .registerWriteHandler(new CustomHeadCellWriteHandler())
            .build()) {
      WriteSheet sheet = EasyExcel.writerSheet(sheetName).build();
      excelWriter.write(dataList, sheet);
    }
  }

  /**
   * 构造 ExcelWriter（SAX 模式，已注册统一 WriteHandler）
   *
   * @param outputStream 目标输出流
   * @param sheetName Sheet 名称（仅用于标识）
   * @param clazz 实体类 Class
   */
  public static <T> ExcelWriter buildExcelWriter(
      OutputStream outputStream, String sheetName, Class<T> clazz) {
    return EasyExcel.write(outputStream, clazz)
        .registerWriteHandler(new CustomHeadCellWriteHandler())
        .build();
  }

  /**
   * 构造 WriteSheet
   *
   * @param sheetName Sheet 名称
   */
  public static WriteSheet buildWriteSheet(String sheetName) {
    return EasyExcel.writerSheet(sheetName).build();
  }

  /**
   * 导出空模板（仅表头）。
   *
   * @param response Http 响应对象
   * @param fileName 文件名（不含后缀）
   * @param clazz 实体类 Class
   */
  public static <T> void exportTemplate(
      HttpServletResponse response, String fileName, Class<T> clazz) throws IOException {
    export(response, fileName, Collections.emptyList(), clazz);
  }

  /**
   * @param file 上传工作簿；本方法拥有并关闭其输入流
   * @param clazz 显式标注Excel字段的映射类型
   * @return 首个Sheet的数据；解析失败也释放输入流
   * @throws IOException 读取/关闭上传流失败
   */
  public static <T> List<T> importExcel(MultipartFile file, Class<T> clazz) throws IOException {
    try (InputStream input = file.getInputStream()) {
      return EasyExcel.read(input, clazz, null).autoCloseStream(false).sheet().doReadSync();
    }
  }

  /**
   * 导入 Excel（指定 Sheet 名称）
   *
   * @param file 上传文件
   * @param sheetName sheet 名称
   * @param clazz 显式标注Excel字段的映射实体类
   * @return 指定Sheet的数据；解析失败也关闭上传流
   * @throws IOException 读取/关闭上传流失败
   */
  public static <T> List<T> importExcel(MultipartFile file, String sheetName, Class<T> clazz)
      throws IOException {
    try (InputStream input = file.getInputStream()) {
      return EasyExcel.read(input, clazz, null)
          .autoCloseStream(false)
          .sheet(sheetName)
          .doReadSync();
    }
  }

  /**
   * 导出多 Sheet 模板（仅表头）。字典下拉等应用侧处理器通过 {@code extraHandlers} 注入。
   *
   * @param response Http 响应对象
   * @param fileName 文件名（不含后缀）
   * @param sheets sheet 定义
   * @param extraHandlers 额外写入处理器（可为字典下拉）
   */
  public static void exportTemplateMultiSheet(
      HttpServletResponse response,
      String fileName,
      List<SheetMeta> sheets,
      WriteHandler... extraHandlers)
      throws IOException {
    setAttachmentResponseHeader(response, String.format("%s_%s.xlsx", fileName, dateTimeNow()));
    var writerBuilder =
        EasyExcel.write(response.getOutputStream())
            .registerWriteHandler(new CustomHeadCellWriteHandler())
            .registerWriteHandler(new FormulaTemplateSheetWriteHandler(sheets));
    if (extraHandlers != null) {
      for (WriteHandler handler : extraHandlers) {
        if (handler != null) {
          writerBuilder.registerWriteHandler(handler);
        }
      }
    }
    try (ExcelWriter excelWriter = writerBuilder.build()) {
      for (int i = 0; i < sheets.size(); i++) {
        SheetMeta sheet = sheets.get(i);
        WriteSheet writeSheet =
            EasyExcel.writerSheet(i, sheet.sheetName()).head(sheet.headClass()).build();
        excelWriter.write(Collections.emptyList(), writeSheet);
      }
    }
  }

  /**
   * 导出多 Sheet 到字节流（用于上传失败文件）
   *
   * @param sheets sheet 数据
   * @return xlsx 字节数组
   */
  public static byte[] exportToStreamMultiSheet(List<SheetData<?>> sheets) throws IOException {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    try (ExcelWriter excelWriter =
        EasyExcel.write(outputStream)
            .registerWriteHandler(new CustomHeadCellWriteHandler())
            .build()) {
      for (int i = 0; i < sheets.size(); i++) {
        SheetData<?> sheet = sheets.get(i);
        WriteSheet writeSheet =
            EasyExcel.writerSheet(i, sheet.sheetName()).head(sheet.headClass()).build();
        excelWriter.write(sheet.dataList(), writeSheet);
      }
    }
    return outputStream.toByteArray();
  }

  private static String sheetNameFromFileName(String fileName) {
    if (fileName == null) {
      return "";
    }
    int idx = fileName.indexOf('_');
    return idx < 0 ? fileName : fileName.substring(0, idx);
  }

  private static String dateTimeNow() {
    return new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
  }

  private static void setAttachmentResponseHeader(HttpServletResponse response, String realFileName)
      throws UnsupportedEncodingException {
    String percentEncodedFileName =
        URLEncoder.encode(realFileName, StandardCharsets.UTF_8).replace("+", "%20");
    String contentDispositionValue =
        "attachment;filename="
            + percentEncodedFileName
            + ";"
            + "filename*="
            + "utf-8''"
            + percentEncodedFileName;
    response.addHeader("Access-Control-Expose-Headers", "Content-Disposition,download-filename");
    response.setHeader("Content-disposition", contentDispositionValue);
    response.setHeader("download-filename", percentEncodedFileName);
  }
}
