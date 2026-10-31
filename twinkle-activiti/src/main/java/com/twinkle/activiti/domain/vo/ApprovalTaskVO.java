package com.twinkle.activiti.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;

/** One engine task/person in one immutable approval round. */
@Data
@Schema(description = "审批轮次人员结果")
public class ApprovalTaskVO {
  @Schema(description = "办理任务ID，提交审批必须原样携带")
  private String taskId;

  @Schema(description = "轮次ID，重新进入节点产生新轮")
  private String roundId;

  @Schema(description = "single/all/any")
  private String mode;

  @Schema(description = "节点ID")
  private String nodeId;

  @Schema(description = "节点名称快照")
  private String nodeName;

  @Schema(description = "审批账号快照")
  private String assignee;

  @Schema(description = "pending/approved/rejected/cancelled")
  private String status;

  @Schema(description = "取消/历史删除原因")
  private String reason;

  @Schema(description = "审批备注")
  private String remark;

  @Schema(description = "创建时间")
  private Date createdAt;

  @Schema(description = "结束时间")
  private Date endedAt;
}
