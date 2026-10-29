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

/** One notifier send attempt result. */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("todo_remind_send_log")
public class TodoRemindSendLog extends BaseEntity {
  @TableId(type = IdType.AUTO)
  @Schema(description = "主键")
  private Long id;

  @Schema(description = "提醒条目 ID")
  private Long itemId;

  @Schema(description = "通道")
  private String channel;

  @Schema(description = "是否成功")
  private Boolean success;

  @Schema(description = "结果摘要")
  private String message;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "发送时刻")
  private Date sentAt;
}
