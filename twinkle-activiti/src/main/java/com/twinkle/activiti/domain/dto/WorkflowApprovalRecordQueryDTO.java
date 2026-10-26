package com.twinkle.activiti.domain.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.core.domain.DataScopeSQL;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 流程审批记录 QueryDTO
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程审批记录")
public class WorkflowApprovalRecordQueryDTO implements DataScopeSQL {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @Schema(description = "业务ID关联业务主键")
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @Schema(description = "业务模块跟实体表名一样")
  private String bizModel;

  /** 流程实例ID */
  @Schema(description = "流程实例ID")
  private String procInstId;

  /** 任务ID */
  @Schema(description = "任务ID")
  private String taskId;

  /** 任务节点Key */
  @Schema(description = "任务节点Key")
  private String taskKey;

  /** 任务节点名称 */
  @Schema(description = "任务节点名称")
  private String taskName;

  /** 审批时间 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "审批时间")
  private LocalDateTime approvedTime;

  /** 审批人 */
  @Schema(description = "审批人")
  private String approver;

  /** 关联单号 */
  @Schema(description = "关联单号")
  private String relateOrderNo;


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

  /** 用于传递数据权限SQL */
  public Map<String, Object> params = new HashMap<>();
  @Override
  public void put(String key, String sql) {
    params.put(key, sql);
  }
}

