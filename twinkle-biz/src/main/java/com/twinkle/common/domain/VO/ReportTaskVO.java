package com.twinkle.common.domain.VO;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 报告任务 VO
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
public class ReportTaskVO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 报告编号 */
  @Schema(description = "报告编号")
  private String reportNum;

  /** 报告名称 */
  @Schema(description = "报告名称")
  private String reportName;

  /** 业务模块 */
  @Schema(description = "业务模块")
  private String bizModel;

  /** 状态 */
  @Schema(description = "状态字典：biz_report_task_status")
  private String status;

  /** 文件ID */
  @Schema(description = "文件ID")
  private String fileId;

  /** 文件名 */
  @Schema(description = "文件名")
  private String fileName;

  /** 文件类型 */
  @Schema(description = "文件类型")
  private String fileType;

  /** 耗时 */
  @Schema(description = "耗时 ms")
  private Long tc;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建时间")
  private LocalDateTime createTime;

  @Schema(description = "创建人")
  private String createName;
}

