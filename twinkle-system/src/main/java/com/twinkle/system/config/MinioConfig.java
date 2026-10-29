package com.twinkle.system.config;


import io.minio.MinioClient;
import lombok.Data;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.StringUtils;

@Data
@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "oss.provider", havingValue = "minio")
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {

    private String endpoint;
    /** Browser-reachable endpoint for presigned URLs; blank falls back to {@link #endpoint}. */
    private String endpointPublic;
    private String accessKey;
    private String secretKey;
    private String bucketName;

    /**
     * Resolve the endpoint used when signing short-lived download URLs.
     * @return trimmed public endpoint, or the internal endpoint when public is unset
     */
    public String resolvePresignEndpoint() {
        if (!StringUtils.hasText(endpointPublic)) {
            return endpoint;
        }
        return endpointPublic.trim();
    }

    /**
     * 使用统一、有界超时的 HTTP 客户端构建 MinIO 连接（容器内 put/get/health）。
     * @param httpClient 平台 HTTP 客户端
     * @return S3 兼容客户端
     */
    @Bean
    @Primary
    public MinioClient minioClient(okhttp3.OkHttpClient httpClient) {
        return buildClient(endpoint, httpClient);
    }

    /**
     * Client whose endpoint appears in presigned URLs. Same instance as {@link #minioClient}
     * when public equals internal so single-host local runs stay unchanged.
     * @param minioClient internal client
     * @param httpClient 平台 HTTP 客户端
     * @return client used only for {@code getPresignedObjectUrl}
     */
    @Bean
    @Qualifier("minioPresignClient")
    public MinioClient minioPresignClient(MinioClient minioClient, okhttp3.OkHttpClient httpClient) {
        String presignEndpoint = resolvePresignEndpoint();
        if (presignEndpoint == null || presignEndpoint.equals(endpoint)) {
            return minioClient;
        }
        return buildClient(presignEndpoint, httpClient);
    }

    private MinioClient buildClient(String targetEndpoint, okhttp3.OkHttpClient httpClient) {
        // Fixed region keeps getPresignedObjectUrl local (no HTTP region lookup against
        // endpointPublic, which is often unreachable from inside Docker).
        return MinioClient.builder()
                .endpoint(targetEndpoint)
                .credentials(accessKey, secretKey)
                .region("us-east-1")
                .httpClient(httpClient)
                .build();
    }

}
