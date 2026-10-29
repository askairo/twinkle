package com.twinkle.todoremind.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.twinkle.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** Reminder rule for one registered workflow business model. */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("todo_remind_rule")
public class TodoRemindRule extends BaseEntity {
  @TableId(type = IdType.AUTO)
  @Schema(description = "主键")
  private Long id;

  @Schema(description = "规则编码")
  private String ruleCode;

  @Schema(description = "业务模型")
  private String bizModel;

  @Schema(description = "通知通道")
  private String channel;

  @Schema(description = "规则是否启用")
  private Boolean enabled;

  @Schema(description = "同一条目最小发送间隔（分钟）")
  private Integer intervalMinutes;

  @Schema(description = "单批发送上限")
  private Integer batchLimit;
}
