package com.twinkle.system.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 通用日志 QueryDTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "通用日志")
public class CommonLogQueryDTO {

  /** 关键字用于模糊查询 */
  @Schema(description = "搜索词用于模糊查询")
  private String search;

  /** 业务模块 */
  @Schema(description = "业务模块")
  private String bizModel;

  /** 级别 */
  @Schema(description = "级别")
  private String level;

  @Schema(description = "开始时间")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private String beginTime;

  @Schema(description = "结束时间")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private String endTime;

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

