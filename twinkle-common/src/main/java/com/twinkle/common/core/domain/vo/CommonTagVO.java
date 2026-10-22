package com.twinkle.common.core.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 描述: 标签实体 biz_common_tag
 *
 * <p>创建日期: 2025-08-28
 *
 * @author dingsheng
 */
@Data
@Builder
@Schema(title = "标签 VO")
public class CommonTagVO {


  @Schema(description = "业务key")
  private String bizKey;

  /** 业务模块跟实体表名一样 */
  @Schema(description = "业务模块")
  private String bizModel;

  /** 业务属性跟实体属性名一样 */
  @Schema(description = "业务模块属性")
  private String bizColumn;

  /** 标签字典：biz_tag */
  @Schema(description = "tag字典：biz_tag")
  private String tag;

  @Schema(description = "备注")
  private String remark;
}

