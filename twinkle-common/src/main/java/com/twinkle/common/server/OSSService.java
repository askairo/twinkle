package com.twinkle.common.server;

import com.aliyun.oss.OSS;
import java.io.InputStream;
import org.springframework.web.multipart.MultipartFile;

public interface OSSService {
  public void uploadFile(
      String bucketName, MultipartFile file, String objectName, String contentType);

  public void uploadFileUrl(String bucketName, String url, String objectName);

  public void uploadFile(
      String bucketName, String objectName, String originalFileName, InputStream inputStream);

  public String getPresignedObjectUrl(String bucketName, String objectName, Integer expires);

  /**
   * 打开对象读取流；客户端/连接资源必须保持有效直到返回流被关闭。
   *
   * @param bucketName 私有存储桶
   * @param objectName 对象标识
   * @return 由调用方通过try-with-resources关闭的对象流
   */
  InputStream openObjectStream(String bucketName, String objectName);

  public OSS getOSSClient();

  public OSS getOSSClient(String endpoint);

  public String getImageBase64(String bucketName, String objectName);

  public String getFileBase64NoTop(String bucketName, String objectName);

  public void renameFileId(String oldFileId, String newFileId);
}
