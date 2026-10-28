package com.twinkle.memo.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 备忘写入契约；不接受身份、逻辑删除或审计字段。 */
@Data
@Schema(description = "备忘表单")
public class MemoDTO {
  @NotBlank
  @Size(max = 200)
  @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
  private String title;

  @Size(max = 10000)
  @Schema(description = "正文")
  private String content;

  @Size(max = 1000)
  @Schema(description = "备注")
  private String remark;
}
