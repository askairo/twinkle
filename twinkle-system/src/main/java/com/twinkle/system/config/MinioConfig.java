package com.twinkle.system.config;


import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "oss.provider", havingValue = "minio")
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {

    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;

    /**
     * 使用统一、有界超时的 HTTP 客户端构建 MinIO 连接。
     * @param httpClient 平台 HTTP 客户端
     * @return S3 兼容客户端
     */
    @Bean
    public MinioClient minioClient(okhttp3.OkHttpClient httpClient) {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .httpClient(httpClient)
                .build();
    }

}


