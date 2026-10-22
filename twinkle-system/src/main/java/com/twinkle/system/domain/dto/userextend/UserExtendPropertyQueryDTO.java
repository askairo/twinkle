package com.twinkle.system.domain.dto.userextend;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 用户扩展属性 QueryDTO
 *
 * <p>创建日期: 2025-07-11
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "用户扩展属性")
public class UserExtendPropertyQueryDTO {

  /** 用户IDPK */
  @Schema(description = "用户ID")
  private Long userId;

  /** 属性类型PK */
  @Schema(description = "属性类型")
  private String type;

  /** 属性值 */
  @Schema(description = "属性值")
  private String value;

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
}

