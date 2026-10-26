package com.twinkle.activiti.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.annotation.LogField;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 描述: 流程审批记录实体 biz_workflow_approval_record
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "biz_workflow_approval_record")
public class WorkflowApprovalRecord {

  @TableField(exist = false)
  public static final String BIZ_MODEL = "biz_workflow_approval_record";

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 业务ID关联业务主键 */
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  private String bizModel;

  /** 流程实例ID */
  private String procInstId;

  /** 任务ID */
  private String taskId;

  /** 任务节点Key */
  private String taskKey;

  /** 任务节点名称 */
  private String taskName;

  /** 审批时间 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime approvedTime;

  /** 审批人 */
  private String approver;

  /** 关联单号 */
  private String relateOrderNo;

  /** 扩展变量以json形式保存扩展信息 */
  private String variables;

  /** 备注 */
  @LogField(name = "备注")
  private String remark;

  /** 是否删除 */
  @TableLogic private Integer isDel;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime createTime;
}

