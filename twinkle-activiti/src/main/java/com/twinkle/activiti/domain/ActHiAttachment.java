package com.twinkle.activiti.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.core.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 描述: 流程审批附件实体 act_hi_attachment
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "act_hi_attachment")
public class ActHiAttachment extends BaseEntity {

  @TableId(value = "id_", type = IdType.INPUT)
  private String id;

  @TableField("rev_")
  private Long rev;

  @TableField("user_id_")
  private String userId;

  /** $column.columnComment */
  @TableField("name_")
  private String name;

  @TableField("description_")
  private String description;

  @TableField("type_")
  private String type;

  @TableField("task_id_")
  private String taskId;

  @TableField("proc_inst_id_")
  private String procInstId;

  @TableField("url_")
  private String url;

  @TableField("content_id_")
  private String contentId;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @TableField("time_")
  private LocalDateTime time;
}

