package com.twinkle.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/** 能力协商结果，不含用户数据或导航状态。 */
@Schema(title = "个人工作台能力")
public record PersonalWorkbenchCapabilitiesVO(
    @Schema(description = "能力是否启用") boolean enabled,
    @Schema(description = "能力契约版本") int version,
    @Schema(description = "个人行动模式") String mode,
    @Schema(description = "是否仅本人范围") boolean personalOnly,
    @Schema(description = "是否提供按单据去重总数") boolean documentTotal) {}
