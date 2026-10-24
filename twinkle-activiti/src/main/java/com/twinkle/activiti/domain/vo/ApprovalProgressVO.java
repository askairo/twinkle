package com.twinkle.activiti.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

/**
 * 审批进度VO
 */
@Data
@Schema(title = "审批进度",description = "审批进度")
public class ApprovalProgressVO {
    /**
     * 流程实例ID
     */
    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "审批人账号，包括已审批，未审批")
    private String approveBy;

    @Schema(description = "审批人姓名，包括已审批，未审批")
    private String approveName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "审批时间")
    private String approvedTime;

    @Schema(description = "流程节点Key")
    private String taskDefKey;

    @Schema(description = "流程节点名称")
    private String taskDefName;

    @Schema(description = "审批备注")
    private String remark;

    @Schema(description = "任务状态 0-待审批 1-已审批 3-审批中 9-跳过")
    private String flowStatus;

    @Schema(description = "排序号")
    private Integer sn;

    @Schema(description = "本节点各轮每位审批人的待办/通过/驳回/取消明细")
    private java.util.List<ApprovalTaskVO> participants;
}

