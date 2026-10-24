package com.twinkle.demo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 申请的稳定接口模型。 */
@Data
@Schema(description = "申请详情")
public class ApplicationVO {
  @Schema(description = "申请 ID") private Long id;
  @Schema(description = "标题") private String title;
  @Schema(description = "说明") private String content;
  @Schema(description = "业务状态") private String status;
  @Schema(description = "申请人 ID") private Long applicantId;
  @Schema(description = "初审人账号") private String reviewer;
  @Schema(description = "最终审批人账号") private String approver;
  @Schema(description = "是否跳过初审") private Boolean skipReview;
  @Schema(description = "初审方式single/all/any") private String reviewMode;
  @Schema(description = "最终审批方式single/all/any") private String approvalMode;
  @Schema(description = "初审人员") private java.util.List<String> reviewers;
  @Schema(description = "最终审批人员") private java.util.List<String> approvers;
}
