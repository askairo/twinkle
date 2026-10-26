package com.twinkle.activiti.domain.vo;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


/**
 * 业务流程 VO
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "业务流程")
@ExcelIgnoreUnannotated
public class WorkflowVO {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 流程实例ID */
    @ExcelProperty("流程实例ID")
    @Schema(description = "流程实例ID")
    private String procInstId;

    @Schema(description = "流程名称")
    private String flowName;

    @Schema(description = "流程KEY")
    private String flowKey;

    /** 业务ID关联业务主键 */
    @ExcelProperty("业务ID关联业务主键")
    @Schema(description = "业务ID关联业务主键")
    private Long bizId;

    /** 业务模块跟实体表名一样 */
    @ExcelProperty("业务模块跟实体表名一样")
    @Schema(description = "业务模块跟实体表名一样")
    private String bizModel;

    /** 当前节点名称 */
    @ExcelProperty("当前节点名称")
    @Schema(description = "当前节点名称")
    private String currentNodeName;

    /** 当前节点Key */
    @ExcelProperty("当前节点Key")
    @Schema(description = "当前节点Key")
    private String currentNodeKey;

    /** 申请人账号 */
    @ExcelProperty("申请人账号")
    @Schema(description = "申请人账号")
    private String applicant;

    /** 申请人姓名 */
    @ExcelProperty("申请人姓名")
    @Schema(description = "申请人姓名")
    private String applicantName;

    /** 申请人ID */
    @ExcelProperty("申请人ID")
    @Schema(description = "申请人ID")
    private Long applicantId;

    /** 申请部门 */
    @ExcelProperty("申请部门")
    @Schema(description = "申请部门")
    private String applyDept;

    /** 申请时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("申请时间")
  @DateTimeFormat("yyyy-MM-dd")
  @ColumnWidth(30)
    @Schema(description = "申请时间")
    private LocalDateTime applyTime;

    /** 待审批人账号 */
    @ExcelProperty("待审批人账号")
    @Schema(description = "待审批人账号")
    private String approverBy;

    /** 待审批人姓名 */
    @ExcelProperty("待审批人姓名")
    @Schema(description = "待审批人姓名")
    private String approverName;

    /** 待审批人ID */
    @ExcelProperty("待审批人ID")
    @Schema(description = "待审批人ID")
    private Long approverId;

    /** 已审批人账号 */
    @ExcelProperty("已审批人账号")
    @Schema(description = "已审批人账号")
    private String approvedBy;

    /** 已审批人姓名 */
    @ExcelProperty("已审批人姓名")
    @Schema(description = "已审批人姓名")
    private String approvedName;

    /** 已审批人ID */
    @ExcelProperty("已审批人ID")
    @Schema(description = "已审批人ID")
    private Long approvedId;

    /** 已审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("已审批时间")
  @DateTimeFormat("yyyy-MM-dd")
  @ColumnWidth(30)
    @Schema(description = "已审批时间")
    private LocalDateTime approvedTime;

    @Schema(description = "状态")
    private int workflowStatus;

    @Schema(description = "状态描述")
    private String workflowStatusStr;


}

