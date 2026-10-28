package com.twinkle.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 选人搜索入参；关键词最长64，条数上限由 AppService 收敛。 */
@Data
@Schema(description = "选人搜索查询")
public class PersonPickerQueryDTO {
  @Schema(description = "账号或显示名关键词，可空")
  private String keyword;

  @Schema(description = "返回上限，默认20，最大50")
  private Integer limit;
}
