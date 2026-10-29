package com.twinkle.memo.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.twinkle.common.annotation.LogField;
import com.twinkle.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 备忘条目；普通单表 CRUD 演练实体，不含审批/附件。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_memo")
public class Memo extends BaseEntity {
  @TableId(type = IdType.AUTO)
  @Schema(description = "主键")
  private Long id;

  @LogField(name = "标题")
  @Schema(description = "标题")
  private String title;

  @LogField(name = "正文")
  @Schema(description = "正文")
  private String content;

  @Schema(description = "归属用户 ID，只能由服务器写入")
  private Long ownerId;
}
