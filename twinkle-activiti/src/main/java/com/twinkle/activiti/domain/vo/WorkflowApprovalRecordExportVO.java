package com.twinkle.activiti.domain.vo;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * 描述: 流程审批记录 ExportVO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程审批记录导出")
@ExcelIgnoreUnannotated
public class WorkflowApprovalRecordExportVO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @ExcelProperty("业务ID关联业务主键*")
  @Schema(description = "业务ID关联业务主键")
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @ExcelProperty("业务模块跟实体表名一样*")
  @Schema(description = "业务模块跟实体表名一样")
  private String bizModel;

  /** 流程实例ID */
  @ExcelProperty("流程实例ID*")
  @Schema(description = "流程实例ID")
  private String procInstId;

  /** 任务ID */
  @ExcelProperty("任务ID")
  @Schema(description = "任务ID")
  private String taskId;

  /** 任务节点Key */
  @ExcelProperty("任务节点Key*")
  @Schema(description = "任务节点Key")
  private String taskKey;

  /** 任务节点名称 */
  @ExcelProperty("任务节点名称*")
  @Schema(description = "任务节点名称")
  private String taskName;

  /** 审批时间 */
  @ExcelProperty("审批时间*")
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
  @ColumnWidth(60)
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "审批时间")
  private LocalDateTime approvedTime;

  /** 审批人 */
  @ExcelProperty("审批人*")
  @Schema(description = "审批人")
  private String approver;

  /** 关联单号 */
  @ExcelProperty("关联单号")
  @Schema(description = "关联单号")
  private String relateOrderNo;

}

