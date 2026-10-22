package com.twinkle.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 用户交接记录 QueryDTO
 *
 * <p>创建日期: 2025-08-20
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "用户交接记录")
public class UserHandoverQueryDTO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 交接人ID */
  @Schema(description = "交接人ID")
  private Long handoverFrom;

  /** 接收人ID */
  @Schema(description = "接收人ID")
  private Long handoverTo;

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

