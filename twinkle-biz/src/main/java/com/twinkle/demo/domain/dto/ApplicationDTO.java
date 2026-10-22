package com.twinkle.demo.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 仅允许用户编辑业务内容，不能注入状态、申请人或引擎变量。 */
@Data
@Schema(description = "Twinkle 申请表单")
public class ApplicationDTO {
  @NotBlank @Size(max = 200) @Schema(description = "申请标题", requiredMode = Schema.RequiredMode.REQUIRED)
  private String title;
  @Size(max = 10000) @Schema(description = "申请说明") private String content;
  @NotBlank @Size(max = 30) @Schema(description = "初审人账号", requiredMode = Schema.RequiredMode.REQUIRED) private String reviewer;
  @NotBlank @Size(max = 30) @Schema(description = "最终审批人账号", requiredMode = Schema.RequiredMode.REQUIRED) private String approver;
  @Schema(description = "是否通过表达式跳过初审，提交后不可修改") private Boolean skipReview = false;
}
