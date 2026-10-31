package com.twinkle.bootstrap;

import io.minio.BucketExistsArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/** 必需的私有存储不可访问时，整体健康状态不能误报 UP。 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "oss.provider", havingValue = "minio")
public class MinioHealthIndicator implements HealthIndicator {
  private final MinioClient client;

  @Value("${minio.bucketName}")
  private String bucket;

  /**
   * 仅检查当前应用桶，不回传地址、凭据或 SDK 异常细节。
   *
   * @return 存储健康状态
   */
  @Override
  public Health health() {
    try {
      return client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())
          ? Health.up().build()
          : Health.down().build();
    } catch (Exception unavailable) {
      return Health.down().build();
    }
  }
}
