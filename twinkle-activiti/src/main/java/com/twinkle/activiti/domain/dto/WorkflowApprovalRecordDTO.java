package com.twinkle.activiti.domain.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.activiti.domain.WorkflowApprovalRecord;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * 描述: 流程审批记录 DTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程审批记录")
public class WorkflowApprovalRecordDTO {

  /** 业务ID关联业务主键 */
  @NotNull(message = "业务ID关联业务主键 必填")
  @Schema(description = "业务ID关联业务主键", required = true)
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @NotBlank(message = "业务模块跟实体表名一样 必填")
  @Schema(description = "业务模块跟实体表名一样", required = true)
  private String bizModel;


  /** 任务节点Key */
  @NotBlank(message = "任务节点Key 必填")
  @Schema(description = "任务节点Key", required = true)
  private String taskKey;

  /** 任务节点名称 */
  @NotBlank(message = "任务节点Key 必填")
  @Schema(description = "任务节点名称")
  private String taskName;


  /** 流程变量 {"purchasePlanItem": [{"id":1,"purchasing":105,"purchasingName":"采购测试1"}]} */
  @Schema(description = "流程变量 key视不同业务而定", example = "{\"operationsManager\": \"运营主管\"}")
  Map<String, Object> variables;

  @Schema(description = "历史流程变量 用于存储提交记录，不参与流程执行，长度限制不大于4000")
  private String bkVariables;

  /** 备注 */
  @Schema(description = "备注")
  private String remark;

  /** 附件 */
  @Schema(description = "审批附件")
  List<AttachmentDTO> attachments;

  /**
   * DTO TO Entity
   *
   * @return WorkflowApprovalRecord
   */
  public WorkflowApprovalRecord toEntity() {
    WorkflowApprovalRecord workflowApprovalRecord = new WorkflowApprovalRecord();
    BeanUtils.copyProperties(this, workflowApprovalRecord);
    workflowApprovalRecord.setVariables(bkVariables);
    return workflowApprovalRecord;
  }
}

