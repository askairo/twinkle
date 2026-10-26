package com.twinkle.activiti.domain.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.twinkle.common.annotation.Excel;

/**
 * 描述: 流程审批记录 ImportDTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程审批记录导入")
public class WorkflowApprovalRecordImportDTO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @Excel(name = "业务ID关联业务主键*")
  @Schema(description = "业务ID关联业务主键", required = true)
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @Excel(name = "业务模块跟实体表名一样*")
  @Schema(description = "业务模块跟实体表名一样", required = true)
  private String bizModel;

  /** 流程实例ID */
  @Excel(name = "流程实例ID*")
  @Schema(description = "流程实例ID", required = true)
  private String procInstId;

  /** 任务ID */
  @Excel(name = "任务ID*")
  @Schema(description = "任务ID", required = true)
  private String taskId;

  /** 任务节点Key */
  @Excel(name = "任务节点Key*")
  @Schema(description = "任务节点Key", required = true)
  private String taskKey;

  /** 任务节点名称 */
  @Excel(name = "任务节点名称*")
  @Schema(description = "任务节点名称", required = true)
  private String taskName;

  /** 审批时间 */
  @Excel(name = "审批时间*", width = 60, dateFormat = "yyyy-MM-dd HH:mm:ss")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "审批时间", required = true)
  private LocalDateTime approvedTime;

  /** 审批人 */
  @Excel(name = "审批人*")
  @Schema(description = "审批人", required = true)
  private String approver;

  /** 关联单号 */
  @Excel(name = "关联单号")
  @Schema(description = "关联单号")
  private String relateOrderNo;

  /** 扩展变量以json形式保存扩展信息 */
  @Excel(name = "扩展变量以json形式保存扩展信息")
  @Schema(description = "扩展变量以json形式保存扩展信息")
  private String variables;

  /** 备注 */
  @Excel(name = "备注")
  @Schema(description = "备注")
  private String remark;

}

