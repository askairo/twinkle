package com.twinkle.common.domain.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 报告任务 QueryDTO
 *
 * <p>创建日期: 2025-11-28
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "报告任务")
public class ReportTaskQueryDTO {

  /** 用户ID */
  @Schema(description = "用户ID", hidden = true)
  public Long createId;

  /** 文件名 */
  @Schema(description = "文件名")
  private String fileName;

  /** 状态 */
  @Schema(description = "状态字典：biz_report_task_status")
  private List<String> status;

  @Schema(description = "时间标记 createTime-创建时间")
  private String timeTag;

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

