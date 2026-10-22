package com.twinkle.common.server;

import com.aliyun.oss.OSS;
import java.io.InputStream;
import org.springframework.web.multipart.MultipartFile;

public interface OSSService {
  public void uploadFile(String bucketName, MultipartFile file, String objectName, String contentType);

  public void uploadFileUrl(String bucketName, String url, String objectName);

  public void uploadFile(String bucketName, String objectName, String originalFileName, InputStream inputStream);

  public String getPresignedObjectUrl(String bucketName, String objectName, Integer expires);

  @Deprecated
  public InputStream getObject(String bucketName, String objectName);

  public OSS getOSSClient();

  public OSS getOSSClient(String endpoint);

  public String getImageBase64(String bucketName, String objectName);

  public String getFileBase64NoTop(String bucketName, String objectName);

  public void renameFileId(String oldFileId, String newFileId);
}

