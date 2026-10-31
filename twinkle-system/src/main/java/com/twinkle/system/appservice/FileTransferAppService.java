package com.twinkle.system.appservice;

import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.service.IFileManager;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 内部生成文件的公开系统入口，上传者来自认证上下文；不直接暴露为HTTP接口。 */
@Service
@RequiredArgsConstructor
public class FileTransferAppService {
  private final IFileManager files;

  /**
   * @param input 调用方负责关闭的流
   * @param name 安全文件名
   * @return 私有文件标识，不是公开URL
   */
  public String upload(InputStream input, String name) {
    requireName(name);
    return files.upload(input, name);
  }

  /**
   * @param name 安全文件名
   * @return 可选提供者的分片标识；MinIO默认报表走通用upload而非阿里分片
   */
  public String initMultipartUpload(String name) {
    requireName(name);
    return files.initMultipartUpload(name);
  }

  /**
   * @param id 内部已初始化的分片文件
   * @param bytes 当前分片
   */
  public void uploadPart(String id, byte[] bytes) {
    SecurityUtils.requireLoginUser();
    files.uploadPart(id, bytes);
  }

  /**
   * @param id 分片文件
   * @return 完成后的私有文件标识
   */
  public String completeMultipartUpload(String id) {
    SecurityUtils.requireLoginUser();
    return files.completeMultipartUpload(id);
  }

  /**
   * @param id 内部分片文件
   */
  public void abortMultipartUpload(String id) {
    SecurityUtils.requireLoginUser();
    files.abortMultipartUpload(id);
  }

  /**
   * @param name 仅名称，不允许路径或响应头控制字符
   */
  private void requireName(String name) {
    SecurityUtils.requireLoginUser();
    if (name == null
        || name.isBlank()
        || name.length() > 200
        || name.contains("/")
        || name.contains("\\")
        || name.chars().anyMatch(Character::isISOControl))
      throw new IllegalArgumentException("生成文件名无效");
  }
}
