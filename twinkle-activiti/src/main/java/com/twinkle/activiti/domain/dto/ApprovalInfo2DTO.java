package com.twinkle.activiti.domain.dto;

import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.constants.ProcessStatus;
import com.twinkle.common.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批信息 DTO
 *
 * @author jacky
 * @date 2024/8/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "审批信息", description = "用于提交审批数据传输，包括附件、流程变量。")
public class ApprovalInfo2DTO {
  @Schema(description = "当前办理任务ID，多人节点必传，防止重复或旧轮请求误办新任务")
  private String taskId;
  /** 审批人 */
  @Schema(description = "审批人账号，默认当前用户", hidden = true)
  @Deprecated
  private String assignee;

  /** 审批人ID */
  @Schema(description = "审批人ID，默认当前用户", hidden = true)
  @Deprecated
  private Long approverId;

  /** 审批人姓名 */
  @Schema(description = "审批人昵称，默认当前用户", hidden = true)
  @Deprecated
  private String approverName;

  /** 业务Key */
  @Schema(description = "业务ID,用于关联业务数据", required = true)
  @NotNull(message = "业务ID不能为空")
  private Long bizId;

  @Schema(description = "功能模块,用于关联业务数据", required = true)
  private String bizModel;

  /** 审批意见：通过1-驳回0 */
  @Schema(description = "审批意见：通过1-驳回0、-1-驳回", required = true)
  @NotNull(message = "审批意见必选")
  private Integer state;

  @Schema(description = "跳转目的节点key", hidden = true)
  private String toTaskDefinitionKey;

  /** 审批备注 */
  @Schema(description = "审批备注", required = true)
//  @NotBlank(message = "审批备注必填")
  private String remark;

  /** 流程变量 {"purchasePlanItem": [{"id":1,"purchasing":105,"purchasingName":"采购测试1"}]} */
  @Schema(description = "流程变量 key视不同业务而定", example = "{\"operationsManager\": \"运营主管\"}")
  Map<String, Object> variables;

  @Schema(description = "历史流程变量 用于存储提交记录，不参与流程执行，长度限制不大于4000")
  private String bkVariables;

  /** 附件 */
  @Schema(description = "审批附件")
  List<AttachmentDTO> attachments;

  public ApprovalInfoDTO toApprovalInfoDTO() {
    return ApprovalInfoDTO.builder()
        .assignee(SecurityUtils.getUsername())
        .state(this.getState())
        .attachments(this.getAttachments())
        .variables(this.getVariables())
        .bkVariables(this.getBkVariables())
        .remark(this.getRemark())
        .toTaskDefinitionKey(this.getToTaskDefinitionKey())
        .build();
  }

  public WorkflowApprovalRecordDTO toInvalidRecordDTO() {
    return WorkflowApprovalRecordDTO.builder()
        .bizId(this.getBizId())
        .bizModel(this.getBizModel())
        .taskKey(ProcessConstants.TASK_INVALID_NODE)
        .taskName(ProcessConstants.TASK_INVALID_NAME)
        .variables(null)
        .remark(this.getRemark())
        .attachments(this.getAttachments())
        .build();
  }
}

