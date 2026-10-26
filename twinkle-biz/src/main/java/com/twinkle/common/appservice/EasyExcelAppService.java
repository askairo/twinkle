package com.twinkle.common.appservice;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.twinkle.common.utils.PageHelperUtils;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import com.twinkle.common.utils.easyexcel.meta.SheetData;
import com.twinkle.system.appservice.FileTransferAppService;
import java.io.*;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;


@Slf4j
@Service
public class EasyExcelAppService {
  private final FileTransferAppService fileManager;

  /** @param fileManager 系统模块内部生成文件公开入口 */
  public EasyExcelAppService(FileTransferAppService fileManager) {
    this.fileManager = fileManager;
  }

  /**
   * 导出并上传到OSS
   *
   * @param fileName 文件名（不含后缀）
   * @param dataList 导出数据
   * @param clazz 数据类型
   * @return 文件ID
   */
  public <V> String exportAndUploadToOss(String fileName, List<V> dataList, Class<V> clazz) {
    String fileId = null;

    try {
      byte[] bytes = EasyExcelUtil.exportToStream(fileName, dataList, clazz);
      fileId = fileManager.upload(new ByteArrayInputStream(bytes), fileName);
    } catch (IOException e) {
      log.warn("{}导出失败：{}", fileName, e.getMessage(), e);
    }

    return fileId;
  }

  /**
   * 导出多 Sheet 并上传到 OSS
   *
   * @param fileName 文件名（含后缀）
   * @param sheets 多 Sheet 数据
   * @return 文件ID
   */
  public String exportMultiSheetAndUploadToOss(
      String fileName, List<SheetData<?>> sheets) {
    String fileId = null;
    try {
      byte[] bytes = EasyExcelUtil.exportToStreamMultiSheet(sheets);
      fileId = fileManager.upload(new ByteArrayInputStream(bytes), fileName);
    } catch (IOException e) {
      log.warn("{}多sheet导出失败：{}", fileName, e.getMessage(), e);
    }
    return fileId;
  }

  /**
   * 基于 EasyExcel SAX 流式写入（PageHelper 分页）+ PipedStream 管道上传到 OSS
   * 存在问题：OSS 签名超时 (RequestTimeTooSkewed) 默认15分钟
   *
   * <p>写入线程由 {@link PageHelperUtils#paginate} 驱动分页，
   * 每页数据通过 {@link ExcelWriter}（SAX 模式）写入 {@link PipedOutputStream}，
   * 主线程同步从 {@link PipedInputStream} 上传，内存中同时仅保留一页数据。
   *
   * @param fileName  文件名（含后缀）
   * @param sheetName Sheet 名称
   * @param select    查询 lambda（例：() -> mapper.selectList(param)）
   * @param pageSize  每页数据量
   * @param clazz     数据类型
   * @return 文件ID
   */
  public <V> String exportAndUploadToOssWithPipedStream(
      String fileName, String sheetName, Supplier<List<V>> select, int pageSize, Class<V> clazz) {

    String fileId = null;
    try (PipedOutputStream pipedOut = new PipedOutputStream();
        PipedInputStream pipedIn = new PipedInputStream(pipedOut)) {

      ExcelWriter excelWriter = EasyExcelUtil.buildExcelWriter(pipedOut, sheetName, clazz);
      WriteSheet sheet = EasyExcelUtil.buildWriteSheet(sheetName);

      // 将写入逻辑改造成同步执行（主线程），以保留代码上下文（如数据权限控制）
      // 将上传逻辑移至异步线程，通过 PipedStream 实现流式读写
      CompletableFuture<String> uploadFuture =
          CompletableFuture.supplyAsync(
              () -> fileManager.upload(pipedIn, fileName), ContextAwareAsyncExecutor.getExecutor());

      try {
        PageHelperUtils.paginate(
            select,
            pageSize,
            (List<V> page) -> {
              excelWriter.write(page, sheet);
              return page.size();
            });
      } finally {
        excelWriter.finish();
        try {
          pipedOut.close();
        } catch (IOException ignored) {
          // 忽略管道关闭异常
        }
      }

      // 获取异步上传完成后的文件 ID
      fileId = uploadFuture.join();

    } catch (IOException e) {
      log.warn("{}分页流式导出失败：{}", fileName, e.getMessage(), e);
    }

    return fileId;
  }

  /**
   * 基于 EasyExcel SAX 流式写入（PageHelper 分页） + 本地临时文件写入 + 延迟上传
   * 解决问题：OSS 签名超时 (RequestTimeTooSkewed) & 大数据量内存溢出
   *
   * @param fileName  文件名（建议含后缀，如：test.xlsx）
   * @param sheetName Excel 工作表名称
   * @param select    分页查询的 Lambda 表达式
   * @param pageSize  每页大小（建议 1000-5000）
   * @param clazz     导出对象的 Class
   * @param <V>       泛型对象
   * @return OSS 返回的文件 ID 或路径
   */
  public <V> String exportAndUploadToOss(
          String fileName,
          String sheetName,
          Supplier<List<V>> select,
          int pageSize,
          Class<V> clazz) {

    String fileId = null;
    File tempFile = null;

    try {
      // 1. 在服务器默认临时目录创建临时文件
      tempFile = File.createTempFile("oss-export-" + System.currentTimeMillis(), ".xlsx");
      log.info("开始流式导出，临时文件路径: {}", tempFile.getAbsolutePath());

      // 2. 使用 EasyExcel 构建写入器，关联到临时文件
      // EasyExcel 默认开启磁盘缓存，内存中仅保留少量数据，非常安全
      try (ExcelWriter excelWriter = EasyExcel.write(tempFile, clazz).build()) {
        WriteSheet writeSheet = EasyExcel.writerSheet(sheetName).build();
        excelWriter.write(List.of(),writeSheet); // 零匹配也生成真实列头，而不是无Sheet文件。

        // 3. 执行分页逻辑
        // 这里调用你的 PageHelperUtils，确保查询是在主线程同步执行
        // 这样可以保留登录用户信息、数据权限 Filter 等上下文
        PageHelperUtils.paginate(
                select,
                pageSize,
                (List<V> pageData) -> {
                  if (pageData != null && !pageData.isEmpty()) {
                    excelWriter.write(pageData, writeSheet);
                    log.info("已写入分页数据，行数: {}", pageData.size());
                    return pageData.size();
                  }
                  return 0;
                }
        );
      }

      // 4. 文件已在本地磁盘完全生成，此时启动上传
      // 注意：这一步生成的 OSS 请求签名是当前时间，不存在 15 分钟超时的风险
      log.info("数据写入完成，开始上传至 OSS: {}", fileName);
      try (InputStream inputStream = new FileInputStream(tempFile)) {
        // 调用你现有的上传方法
        fileId = fileManager.upload(inputStream, fileName);
      }
      log.info("上传成功，文件 ID: {}", fileId);

    } catch (Exception e) {
      throw new IllegalStateException("报表生成或上传失败，请重试",e);
    } finally {
      // 5. 必须在 finally 块清理临时文件，防止磁盘写满
      if (tempFile != null && tempFile.exists()) {
        try {
          Files.delete(tempFile.toPath());
          log.info("临时文件已清理: {}", tempFile.getAbsolutePath());
        } catch (Exception e) {
          log.warn("清理临时文件失败: {}", tempFile.getAbsolutePath(), e);
        }
      }
    }

    return fileId;
  }

  /**
   * 基于 EasyExcel SXSSFWorkbook 流式写入（PageHelper 分页） + 分片上传至 OSS
   * 解决问题：OSS 签名超时 (RequestTimeTooSkewed) & 大数据量内存溢出
   *
   * <p><b>原实现存在两个问题：</b>
   * <ol>
   *   <li>使用 .inMemory(true)，底层为 XSSFWorkbook，会将所有已写入的行/单元格保留在内存中。
   *       随着分页写入的累积，内存不断增长，最终导致 GC 压力骤增和 OOM。</li>
   *   <li>使用 ByteArrayOutputStream 作为输出流，并在 paginate 循环中检查 buffer.size() >= 5MB
   *       来触发分片上传。但 ExcelWriter（无论 XSSFWorkbook 还是 SXSSFWorkbook）在 write() 时
   *       不会向 OutputStream 写入任何数据，仅在 finish() 时才通过 ZipOutputStream 写入。
   *       因此 paginate 循环中 buffer.size() 始终为 0，5MB 分片检查永远不会触发，
   *       所有数据在 finish() 后一次性驻留 ByteArrayOutputStream，分片上传形同虚设。</li>
   * </ol>
   *
   * <p><b>优化方案：</b>
   * <ol>
   *   <li>移除 .inMemory(true)，使用 EasyExcel 默认的 SXSSFWorkbook（流式模式），
   *       仅在内存中保留少量行窗口（默认100行），其余自动刷盘，从根本上解决内存累积问题。</li>
   *   <li>使用自定义 {@link MultipartUploadOutputStream} 替代 ByteArrayOutputStream。
   *       与 ByteArrayOutputStream 的被动累积不同，MultipartUploadOutputStream 将分片逻辑
   *       内置于 write() 方法中：当 finish() 执行时，POI 通过 ZipOutputStream 对自定义
   *       OutputStream 发起多次 write() 调用，每次 write() 都会被拦截并累积到内部 5MB 缓冲区，
   *       缓冲区满后自动触发 uploadPart 并清空重置。整个 XLSX 永远不会全量驻留内存。</li>
   * </ol>
   *
   * <p><b>内存占用</b> = SXSSFWorkbook 行窗口（~100行） + 5MB 上传缓冲区
   *
   * @param fileName 保存的文件名
   * @param sheetName Excel 工作表名称
   * @param select PageHelper 查询逻辑
   * @param pageSize 分页大小 (建议 500-1000)
   * @param clazz 映射实体
   */
  public <V> String exportAndUploadToOssStreaming(
      String fileName, String sheetName, Supplier<List<V>> select, int pageSize, Class<V> clazz) {
    String fileId = fileManager.initMultipartUpload(fileName);

    try (var partOut = new MultipartUploadOutputStream(fileId, fileManager, 5 * 1024 * 1024)) {
      try (ExcelWriter excelWriter = EasyExcel.write(partOut, clazz).build()) {
        WriteSheet writeSheet = EasyExcel.writerSheet(sheetName).build();

        PageHelperUtils.paginate(
            select,
            pageSize,
            (List<V> pageData) -> {
              if (pageData != null && !pageData.isEmpty()) {
                StopWatch sw = new StopWatch("ExportPart-" + pageData.size());
                sw.start("excelWriter.write");
                excelWriter.write(pageData, writeSheet);
                sw.stop();
                log.info("excel写入耗时统计: \n{}", sw.prettyPrint());
                return pageData.size();
              }
              return 0;
            });
      }

      fileId = fileManager.completeMultipartUpload(fileId);
      log.info("流式导出并分片上传完成: {}", fileId);
      return fileId;
    } catch (Exception e) {
      fileManager.abortMultipartUpload(fileId);
      log.warn("{}流式导出并分片上传失败{}", fileName, e.getMessage(), e);
      return null;
    }
  }

  /**
   * 自动分片上传的 OutputStream
   *
   * <p>与 ByteArrayOutputStream 的核心区别：ByteArrayOutputStream 是被动容器，只能在外部检查其大小，
   * 但由于 ExcelWriter 仅在 finish() 时才向 OutputStream 写入数据，外部的大小检查无法在正确的时机触发。
   * 而本类将分片逻辑内置于 {@link #write(byte[], int, int)} 方法中，当 finish() 通过 ZipOutputStream
   * 发起多次 write() 调用时，每次调用都会被拦截：数据累积到内部缓冲区，达到 partSize 阈值后自动触发
   * 一次 OSS 分片上传并清空缓冲区。{@link #close()} 时将剩余不足 partSize 的数据作为最后一个分片上传。
   */
  private static class MultipartUploadOutputStream extends OutputStream {
    private final String fileId;
    private final FileTransferAppService fileManager;
    private final byte[] buffer;
    private final int partSize;
    private int pos;

    MultipartUploadOutputStream(String fileId, FileTransferAppService fileManager, int partSize) {
      this.fileId = fileId;
      this.fileManager = fileManager;
      this.partSize = partSize;
      this.buffer = new byte[partSize];
      this.pos = 0;
    }

    @Override
    public void write(int b) {
      buffer[pos++] = (byte) b;
      if (pos >= partSize) {
        flushPart();
      }
    }

    @Override
    public void write(byte[] b, int off, int len) {
      int remaining = len;
      int srcOff = off;
      while (remaining > 0) {
        int toCopy = Math.min(remaining, partSize - pos);
        System.arraycopy(b, srcOff, buffer, pos, toCopy);
        pos += toCopy;
        srcOff += toCopy;
        remaining -= toCopy;
        if (pos >= partSize) {
          flushPart();
        }
      }
    }

    private void flushPart() {
      if (pos > 0) {
        fileManager.uploadPart(fileId, java.util.Arrays.copyOf(buffer, pos));
        pos = 0;
      }
    }

    @Override
    public void close() {
      flushPart();
    }
  }
}

