package com.twinkle.common.utils.file;

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * 描述: 临时文件帮助类
 *
 * <p>借助FileUtil生成临时文件，并在业务逻辑执行完成后清理临时文件 等
 *
 * <p>创建日期: 2025/7/10
 *
 * @author dingsheng
 */
@Slf4j
public class TempFileHelper {

  /**
   * 从 OSS 下载文件，写临时文件，执行业务逻辑后自动删除临时文件
   *
   * @param fileId OSS文件ID
   * @param filename 原始文件名，邮件附件名用
   * @param business 业务处理函数，传入临时文件
   */
  public static void withTempFileFromOss(String fileId, String filename, Consumer<File> business) {
    byte[] data = FileUtils.getFromOss(fileId);

    // 临时文件放系统临时目录，文件名加UUID防冲突
    String tmpFileName = UUID.randomUUID() + "_" + filename;
    File tmpFile = new File(FileUtil.getTmpDir(), tmpFileName);

    try {
      FileUtil.writeBytes(data, tmpFile);

      // 业务逻辑执行，传入临时文件
      business.accept(tmpFile);

    } catch (Exception e) {
      throw new RuntimeException("处理临时文件业务失败", e);
    } finally {
      // 业务完成，清理临时文件
      if (tmpFile.exists() && !tmpFile.delete()) {
        log.warn("临时文件删除失败: {}", tmpFile.getAbsolutePath());
      }
    }
  }
}

