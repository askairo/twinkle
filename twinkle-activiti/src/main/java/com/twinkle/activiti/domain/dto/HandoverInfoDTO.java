package com.twinkle.activiti.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(title = "审批转交DTO")
public record HandoverInfoDTO(
    @Schema(description = "流程实例ID", requiredMode = Schema.RequiredMode.REQUIRED) String procInstId,
    @Schema(description = "交接人账号", requiredMode = Schema.RequiredMode.REQUIRED) String handoverFrom,
    @Schema(description = "接受人账号", requiredMode = Schema.RequiredMode.REQUIRED)
        String handoverTo) {}

