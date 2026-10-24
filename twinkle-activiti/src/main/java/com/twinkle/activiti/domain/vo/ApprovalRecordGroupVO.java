package com.twinkle.activiti.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.util.List;

/**
 * 供应商开发申请VO
 * 
 * @author jackyfan
 * @date 2024-07-05
 */
@Data
@Schema(title = "审批记录集合",description = "分组汇集审批记录")
public class ApprovalRecordGroupVO
{
   @Schema(description = "审批记录")
   private List<ApprovalRecordVO> records;

   @Schema(description = "流程节点Key")
   private String taskDefKey;

   @Schema(description = "流程节点名称")
   private String taskDefName;

   @Schema(description = "排序号")
   private String sn;

   @Schema(description = "包含已取消任务的各轮人员历史")
   private java.util.List<ApprovalTaskVO> participants;


}

