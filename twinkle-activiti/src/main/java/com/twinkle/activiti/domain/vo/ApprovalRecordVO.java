package com.twinkle.activiti.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.core.domain.vo.CommonTagVO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 新品开发计划审批 DTO
 *
 * @author dingsheng
 * @date 2024/6/28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "审批记录", description = "用于返回审批记录信息，包括附件。")
public class ApprovalRecordVO {

  @Schema(description = "审批记录ID 对应biz_workflow_approval_record表ID")
  private Long id;

  /** 流程实例ID */
  @Schema(description = "流程实例ID")
  private String processInstanceId;

  /** 审批人 */
  @Schema(description = "审批人账号")
  private Long approvedId;

  @Schema(description = "审批人账号")
  private String approvedBy;

  @Schema(description = "审批人姓名")
  private String approvedName;

  @Schema(description = "审批部门名称")
  private String deptName;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "审批时间")
  private String approvedTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "任务开始时间")
  private String taskStartTime;

  /** 审批意见：通过1-驳回0 */
  @Schema(description = "审批意见：通过1-驳回0")
  private Integer state;

  @Schema(description = "流程节点Key")
  private String taskDefKey;

  @Schema(description = "流程节点名称")
  private String taskDefName;

  /** 审批备注 */
  @Schema(description = "审批备注")
  private String remark;

  /** 业务Key */
  @Schema(description = "业务Key,用于关联业务数据")
  private String businessKey;

  /** 任务ID */
  private String taskId;

  /** 扩展变量以json形式保存扩展信息 */
  private String variables;

  /** 附件 */
  @Schema(description = "审批附件")
  List<AttachmentVO> attachments;

  @Schema(description = "标签字典：biz_tag")
  private List<CommonTagVO> tags;
}

