package com.twinkle.bizexample.domain.vo;

import com.twinkle.activiti.domain.vo.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** 已经业务授权的真实流程快照。 */
public record BizExampleApprovalVO(
    @Schema(description = "流程进度") List<ApprovalProgressVO> progress,
    @Schema(description = "审批记录分组") List<ApprovalRecordGroupVO> records,
    @Schema(description = "实际办理任务与历史") List<ApprovalTaskVO> tasks,
    @Schema(description = "本人可审批的当前任务ID") String currentTaskId,
    @Schema(description = "当前状态和权限是否允许本人审批") boolean canApprove) {}
