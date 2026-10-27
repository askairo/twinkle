package com.twinkle.common.domain.VO;

import io.swagger.v3.oas.annotations.media.Schema;

/** 本人导出中心能力，不代表数据授权。 */
@Schema(title = "导出中心能力")
public record ReportCapabilitiesVO(@Schema(description = "是否支持本人导出中心") boolean enabled) {}
