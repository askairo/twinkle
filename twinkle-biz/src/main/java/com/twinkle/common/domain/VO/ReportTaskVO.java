package com.twinkle.common.domain.VO;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;

/** 本人报表视图；不携带文件标识或永久下载地址。 */
@Data
public class ReportTaskVO {
  @Schema(description = "精确任务ID")
  private String id;

  @Schema(description = "报表流水号")
  private String reportNum;

  @Schema(description = "报表名称")
  private String reportName;

  @Schema(description = "业务模块")
  private String bizModel;

  @Schema(description = "任务真实状态，历史未知状态原样返回")
  private String status;

  @Schema(description = "文件名")
  private String fileName;

  @Schema(description = "文件类型")
  private String fileType;

  @Schema(description = "耗时毫秒")
  private Long tc;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建时间")
  private Date createTime;

  @Schema(description = "创建人")
  private String createName;

  @Schema(description = "失败时的安全可行动提示")
  private String failureMessage;
}
