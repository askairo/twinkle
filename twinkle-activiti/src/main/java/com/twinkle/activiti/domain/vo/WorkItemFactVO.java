package com.twinkle.activiti.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/** Public credential-free current document/action fact, with an exact server ID. */
public record WorkItemFactVO(
    @Schema(description = "Registered business model") String bizModel,
    @Schema(description = "Exact business document ID") Long bizId,
    @Schema(description = "approve/resubmit current action") String taskKind) {}
