package com.twinkle.common.domain.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import lombok.Data;

/** 导出中心查询白名单；不接收创建人、SQL或排序表达式。 */
@Data
public class ReportTaskQueryDTO {
  @Size(max = 200)
  @Schema(description = "文件名或报表名称关键词")
  private String fileName;

  @Size(max = 4)
  @Schema(description = "WAITING/RUNNING/SUCCESS/FAIL状态集合，可空")
  private List<@Size(max = 16) String> status;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建起始时间，含秒")
  private Date beginTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建结束时间，含秒")
  private Date endTime;
}
