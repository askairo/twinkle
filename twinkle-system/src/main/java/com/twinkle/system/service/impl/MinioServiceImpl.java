package com.twinkle.system.service.impl;

import com.aliyun.oss.OSS;
import com.twinkle.common.server.OSSService;
import io.minio.BucketExistsArgs;
import io.minio.CopyObjectArgs;
import io.minio.CopySource;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Twinkle 本地 S3 存储适配，桶保持私有，仅通过认证接口和短期签名访问。 */
@Service
@ConditionalOnProperty(name = "oss.provider", havingValue = "minio")
public class MinioServiceImpl implements OSSService {
  private final MinioClient client;
  private final MinioClient presignClient;

  @Value("${minio.bucketName}")
  private String defaultBucket;

  /**
   * Single-client construction for tests and same-endpoint local runs.
   *
   * @param client shared MinIO client for put/get and presign
   */
  public MinioServiceImpl(MinioClient client) {
    this(client, client);
  }

  /**
   * Split internal vs presign clients so Docker service-name endpoints stay off browser URLs.
   *
   * @param client put/get/health/bucket client (internal endpoint)
   * @param presignClient client whose endpoint is embedded in signed URLs
   */
  @Autowired
  public MinioServiceImpl(
      MinioClient client, @Qualifier("minioPresignClient") MinioClient presignClient) {
    this.client = client;
    this.presignClient = presignClient;
  }

  /** 检查并仅创建缺失的专用桶，不改变已有桶权限或内容。 */
  @PostConstruct
  public void initializeBucket() {
    try {
      if (!client.bucketExists(BucketExistsArgs.builder().bucket(defaultBucket).build())) {
        client.makeBucket(MakeBucketArgs.builder().bucket(defaultBucket).build());
      }
    } catch (Exception error) {
      throw new IllegalStateException("MinIO 未就绪或桶不可访问，请检查本地服务和凭据。", error);
    }
  }

  /**
   * 上传 HTTP 文件，关闭本方法创建的流。
   *
   * @param bucketName 私有桶
   * @param file 文件
   * @param objectName 对象标识
   * @param contentType 文件内容类型
   */
  @Override
  public void uploadFile(
      String bucketName, MultipartFile file, String objectName, String contentType) {
    try (InputStream input = file.getInputStream()) {
      uploadFile(bucketName, objectName, file.getOriginalFilename(), input);
    } catch (IOException error) {
      throw new IllegalStateException("文件读取失败。", error);
    }
  }

  /**
   * 默认禁用远程 URL 导入，避免绕过授权访问内网。
   *
   * @param bucketName 目标桶
   * @param url 远程地址
   * @param objectName 对象标识
   */
  @Override
  public void uploadFileUrl(String bucketName, String url, String objectName) {
    throw new UnsupportedOperationException("模板默认禁用远程 URL 导入，请使用已授权的文件上传。");
  }

  /**
   * 上传未知长度输入流；不使用 available() 推断文件大小。
   *
   * @param bucketName 目标桶
   * @param objectName 对象标识
   * @param originalFileName 原始名称，仅用于识别内容类型
   * @param inputStream 调用方负责关闭的输入流
   */
  @Override
  public void uploadFile(
      String bucketName, String objectName, String originalFileName, InputStream inputStream) {
    try {
      client.putObject(
          PutObjectArgs.builder()
              .bucket(bucketName)
              .object(objectName)
              .contentType(
                  MediaTypeFactory.getMediaType(
                          originalFileName == null ? "file" : originalFileName)
                      .map(Object::toString)
                      .orElse("application/octet-stream"))
              .stream(inputStream, -1, 10 * 1024 * 1024)
              .build());
    } catch (Exception error) {
      throw new IllegalStateException("文件上传失败，请检查存储服务。", error);
    }
  }

  /**
   * 创建短期 GET 签名 URL（签名绑签发客户端 endpoint，禁止事后改 host）。
   *
   * @param bucketName 私有桶
   * @param objectName 对象标识
   * @param expires 有效秒数，范围 1 到 3600
   * @return 带短期签名的 URL，不应记录到日志
   */
  @Override
  public String getPresignedObjectUrl(String bucketName, String objectName, Integer expires) {
    try {
      int seconds = Math.max(1, Math.min(expires == null ? 60 : expires, 3600));
      return presignClient.getPresignedObjectUrl(
          GetPresignedObjectUrlArgs.builder()
              .bucket(bucketName)
              .object(objectName)
              .method(Method.GET)
              .expiry(seconds)
              .build());
    } catch (Exception error) {
      throw new IllegalStateException("无法生成文件访问链接。", error);
    }
  }

  /**
   * 获取对象流。
   *
   * @param bucketName 私有桶
   * @param objectName 对象标识
   * @return 由调用方关闭的对象流
   */
  @Override
  public InputStream openObjectStream(String bucketName, String objectName) {
    try {
      return client.getObject(
          GetObjectArgs.builder().bucket(bucketName).object(objectName).build());
    } catch (Exception error) {
      throw new IllegalStateException("文件不存在或当前无法访问。", error);
    }
  }

  /**
   * 不向调用方伪造阿里 OSS 客户端；使用 openObjectStream 等存储接口。
   *
   * @return 不返回，此提供者不具备阿里 SDK 能力
   */
  @Override
  public OSS getOSSClient() {
    throw new UnsupportedOperationException("当前存储是 MinIO，不支持阿里 OSS 专属操作。");
  }

  /**
   * 不创建阿里专属客户端。
   *
   * @param endpoint 阿里端点
   * @return 不返回，此提供者不支持该操作
   */
  @Override
  public OSS getOSSClient(String endpoint) {
    return getOSSClient();
  }

  /**
   * 将图片转换为浏览器 data URL。
   *
   * @param bucketName 私有桶
   * @param objectName 对象标识
   * @return data URL
   */
  @Override
  public String getImageBase64(String bucketName, String objectName) {
    String type =
        MediaTypeFactory.getMediaType(objectName)
            .map(Object::toString)
            .orElse("application/octet-stream");
    return "data:" + type + ";base64," + getFileBase64NoTop(bucketName, objectName);
  }

  /**
   * 有界读取文件并返回 Base64。
   *
   * @param bucketName 私有桶
   * @param objectName 对象标识
   * @return 不带 data 前缀的 Base64
   */
  @Override
  public String getFileBase64NoTop(String bucketName, String objectName) {
    try (InputStream input = openObjectStream(bucketName, objectName)) {
      byte[] bytes = input.readNBytes(20 * 1024 * 1024 + 1);
      if (bytes.length > 20 * 1024 * 1024)
        throw new IllegalArgumentException("Base64 预览限制为 20MB，请下载原文件。");
      return Base64.getEncoder().encodeToString(bytes);
    } catch (IOException error) {
      throw new IllegalStateException("文件读取失败。", error);
    }
  }

  /**
   * 复制成功后删除旧对象；业务元数据应由上层同步维护。
   *
   * @param oldFileId 原对象
   * @param newFileId 新对象
   */
  @Override
  public void renameFileId(String oldFileId, String newFileId) {
    try {
      client.copyObject(
          CopyObjectArgs.builder()
              .bucket(defaultBucket)
              .object(newFileId)
              .source(CopySource.builder().bucket(defaultBucket).object(oldFileId).build())
              .build());
      client.removeObject(
          RemoveObjectArgs.builder().bucket(defaultBucket).object(oldFileId).build());
    } catch (Exception error) {
      throw new IllegalStateException("文件重命名失败。", error);
    }
  }
}
