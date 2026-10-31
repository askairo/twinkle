package com.twinkle.bizexample.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/** 不返回存储地址或匿名URL。 */
public record BizExampleAttachmentVO(
    @Schema(description = "关系ID字符串") String id,
    @Schema(description = "文件标识，下载仍需认证和业务权限") String fileId,
    @Schema(description = "服务端记录的文件名") String fileName,
    @Schema(description = "已验证类型") String contentType) {}
