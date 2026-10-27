package com.twinkle.generator.domain.vo;

import com.twinkle.generator.domain.GenTable;
import com.twinkle.generator.domain.GenTableColumn;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** 生成配置详情，保留data内部info/rows/tables字段。 */
@Schema(title = "生成配置详情")
public record GenTableInfoVO(
    @Schema(description = "当前表配置") GenTable info,
    @Schema(description = "当前表字段配置") List<GenTableColumn> rows,
    @Schema(description = "可选关联表配置") List<GenTable> tables) {}
