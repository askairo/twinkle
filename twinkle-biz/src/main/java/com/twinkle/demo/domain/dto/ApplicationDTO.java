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
  @Size(max = 30) @Schema(description = "兼容单初审人，未传reviewers时使用") private String reviewer;
  @Size(max = 30) @Schema(description = "兼容单审批人，未传approvers时使用") private String approver;
  @jakarta.validation.constraints.Pattern(regexp = "single|all|any") @Schema(description = "初审方式") private String reviewMode = "single";
  @jakarta.validation.constraints.Pattern(regexp = "single|all|any") @Schema(description = "最终审批方式") private String approvalMode = "single";
  @Size(max = 30) @Schema(description = "初审人账号列表") private java.util.List<@NotBlank @Size(max = 30) String> reviewers;
  @Size(max = 30) @Schema(description = "最终审批人账号列表") private java.util.List<@NotBlank @Size(max = 30) String> approvers;
  @Schema(description = "是否通过表达式跳过初审，提交后不可修改") private Boolean skipReview = false;
}
