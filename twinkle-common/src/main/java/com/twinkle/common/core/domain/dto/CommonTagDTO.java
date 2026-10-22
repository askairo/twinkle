package com.twinkle.common.core.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 标签 DTO
 *
 * <p>创建日期: 2025-08-28
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "标签 DTO")
public class CommonTagDTO {

  /** 业务ID关联业务主键 */
  @NotNull(message = "业务ID关联业务主键 必填")
  @Schema(description = "业务ID关联业务主键", required = true)
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @NotBlank(message = "业务模块跟实体表名一样 必填")
  @Schema(description = "业务模块跟实体表名一样", required = true)
  private String bizModel;

  /** 业务属性跟实体属性名一样 */
  @Schema(description = "业务属性跟实体属性名一样")
  private String bizColumn;

  /** 标签字典：biz_tag */
  @NotBlank(message = "标签字典：biz_tag 必填")
  @Schema(description = "标签字典：biz_tag", required = true)
  private String tag;

  /** 备注 */
  @Schema(description = "备注")
  private String remark;
}

