package com.twinkle.todoremind.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** Synced pending/sent reminder fact; complementary to WorkItemFact query layer. */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("todo_remind_item")
public class TodoRemindItem extends BaseEntity {
  @TableId(type = IdType.AUTO)
  @Schema(description = "主键")
  private Long id;

  @Schema(description = "规则 ID")
  private Long ruleId;

  @Schema(description = "业务模型")
  private String bizModel;

  @Schema(description = "业务单据 ID")
  private Long bizId;

  @Schema(description = "approve/resubmit")
  private String taskKind;

  @Schema(description = "待办人账号")
  private String assignee;

  @Schema(description = "提醒标题")
  private String title;

  @Schema(description = "pending/sent/closed/failed")
  private String status;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "下次可发送时间")
  private Date nextSendTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "上次发送时间")
  private Date lastSendTime;

  @Schema(description = "累计发送次数")
  private Integer sendCount;

  @Schema(description = "最近失败信息")
  private String lastError;
}
