package com.twinkle.activiti.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 内部审批 DTO（身份取自服务端会话，不接受客户端伪造字段）。
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "审批信息", description = "内部审批数据；申请人/审批人身份由会话确定。")
public class ApprovalInfoDTO {

  /** 流程实例ID */
  @Schema(description = "流程实例ID", required = true)
  @NotBlank(message = "processInstanceId不能为空")
  private String processInstanceId;

  /** 业务Key */
  @Schema(description = "业务Key,用于关联业务数据", required = true)
  @NotBlank(message = "businessKey不能为空")
  private String businessKey;

  /** 审批意见：通过1-驳回0 */
  @Schema(description = "审批意见：通过1-驳回0", required = true)
  @NotNull(message = "审批意见必选")
  private Integer state;

  @Schema(description = "跳转目的节点key", hidden = true, example = "task_purchasing")
  private String toTaskDefinitionKey;

  /** 审批备注 */
  @Schema(description = "审批备注")
  private String remark;

  /** 流程变量 */
  @Schema(description = "流程变量", example = "{\"purchaser\":\"tony\"}")
  Map<String, Object> variables;

  @Schema(description = "历史流程变量 用于存储提交记录，不参与流程执行，长度限制不大于4000")
  private String bkVariables;

  /** 附件 */
  @Schema(description = "审批附件")
  List<AttachmentDTO> attachments;

  public ApprovalInfo2DTO toApprovalInfo2DTO(String bizModel) {
    return ApprovalInfo2DTO.builder()
        .bizId(Long.valueOf(businessKey))
        .bizModel(bizModel)
        .state(state)
        .remark(remark)
        .attachments(attachments)
        .variables(variables)
        .bkVariables(bkVariables)
        .build();
  }
}
