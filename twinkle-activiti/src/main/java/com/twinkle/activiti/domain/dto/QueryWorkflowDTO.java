package com.twinkle.activiti.domain.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 业务流程 DTO
 * 
 * @author twinkle
 * @date 2024-08-21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "业务流程")
public class QueryWorkflowDTO {


    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;


    /** 流程实例ID */
    @Schema(description = "流程实例ID")
    private String procInstId;


    /** 业务ID关联业务主键 */
    @Schema(description = "业务ID关联业务主键")
    private Long bizId;


    /** 业务模块跟实体表名一样 */
    @Schema(description = "业务模块跟实体表名一样")
    private String bizModel;


    /** 当前节点名称 */
    @Schema(description = "当前节点名称")
    private String currentNodeName;


    /** 当前节点Key */
    @Schema(description = "当前节点Key")
    private String currentNodeKey;


    /** 申请人账号 */
    @Schema(description = "申请人账号")
    private String applicant;


    /** 申请人姓名 */
    @Schema(description = "申请人姓名")
    private String applicantName;


    /** 申请人ID */
    @Schema(description = "申请人ID")
    private Long applicantId;


    /** 申请部门 */
    @Schema(description = "申请部门")
    private String applyDept;


    /** 申请时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "申请时间")
    private LocalDateTime applyTime;


    /** 待审批人账号 */
    @Schema(description = "待审批人账号")
    private String approverBy;


    /** 待审批人姓名 */
    @Schema(description = "待审批人姓名")
    private String approverName;


    /** 待审批人ID */
    @Schema(description = "待审批人ID")
    private Long approverId;


    /** 已审批人账号 */
    @Schema(description = "已审批人账号")
    private String approvedBy;


    /** 已审批人姓名 */
    @Schema(description = "已审批人姓名")
    private String approvedName;


    /** 已审批人ID */
    @Schema(description = "已审批人ID")
    private Long approvedId;

    @Schema(description = "流程状态")
    private Integer workflowStatus;

    /** 已审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "已审批时间")
    private LocalDateTime approvedTime;

    @Schema(description = "流程KEY")
    private String flowKey;

    @Schema(description = "流程名称")
    private String flowName;

    /** 开始时间 */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String beginTime;

    /** 结束时间 */
    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String endTime;

    /** 时间标记 */
    @Schema(description = "时间标记 0-申请时间 1-审批时间(审批完成页面的完成时间)")
    private Integer timeTag;

    /** 当前记录起始索引 */
    @Schema(description = "当前记录起始索引")
    public String pageNum;

    /** 每页显示记录数 */
    @Schema(description = "每页显示记录数")
    public String pageSize;

    /** 排序列 */
    @Schema(description = "排序字段")
    public String orderByColumn;

    /** 排序的方向 "desc" 或者 "asc" */
    @Schema(description = "排序的方向(asc-顺序 desc-倒序 默认asc)")
    public String isAsc;

}

