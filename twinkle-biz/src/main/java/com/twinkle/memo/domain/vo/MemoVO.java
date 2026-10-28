package com.twinkle.memo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;

/** 备忘稳定展示模型。 */
@Data
@Schema(description = "备忘详情")
public class MemoVO {
  @Schema(description = "主键，字符串避免前端 Number 丢精度")
  private String id;

  @Schema(description = "标题")
  private String title;

  @Schema(description = "正文")
  private String content;

  @Schema(description = "备注")
  private String remark;

  @Schema(description = "归属用户 ID")
  private String ownerId;

  @Schema(description = "创建人账号")
  private String createBy;

  @Schema(description = "创建人姓名")
  private String createName;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建时间")
  private Date createTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "更新时间")
  private Date updateTime;
}
