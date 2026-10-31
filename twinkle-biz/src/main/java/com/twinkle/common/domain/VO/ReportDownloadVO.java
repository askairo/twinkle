package com.twinkle.common.domain.VO;

import io.swagger.v3.oas.annotations.media.Schema;

/** 授权后即时签发；禁止缓存、记录日志或持久化此响应中的签名URL。 */
public record ReportDownloadVO(
    @Schema(description = "短时私有MinIO下载链接，持有者在有效期可访问") String url,
    @Schema(description = "建议下载文件名") String fileName,
    @Schema(description = "链接有效秒数") int expiresInSeconds) {}
