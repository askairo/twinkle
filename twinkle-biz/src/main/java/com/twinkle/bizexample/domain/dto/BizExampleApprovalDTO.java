package com.twinkle.bizexample.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

/** 供应商办理白名单；不接收身份、模型、目标节点或引擎变量。 */
@Data
public class BizExampleApprovalDTO {
  @NotBlank
  @Size(max = 100)
  @Schema(description = "当前有效任务ID")
  private String taskId;

  @NotNull
  @Min(0)
  @Max(1)
  @Schema(description = "1通过，0退回申请人")
  private Integer state;

  @Size(max = 1000)
  @Schema(description = "审批备注，驳回必须填写原因")
  private String remark;
}
