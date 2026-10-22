package com.twinkle.common.domain.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 报告任务 DTO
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
public class ReportTaskDTO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 报告名称 */
  @NotBlank(message = "报告名称 必填")
  @Schema(description = "报告名称", requiredMode = Schema.RequiredMode.REQUIRED)
  private String reportName;

  /** 业务模块 */
  @Schema(description = "业务模块")
  private String bizModel;

  /** 状态 */
  @NotBlank(message = "状态 必填")
  @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED)
  private String status;

  /** 文件ID */
  @NotBlank(message = "文件ID 必填")
  @Schema(description = "文件ID", requiredMode = Schema.RequiredMode.REQUIRED)
  private String fileId;

  /** 文件名 */
  @NotBlank(message = "文件名 必填")
  @Schema(description = "文件名", requiredMode = Schema.RequiredMode.REQUIRED)
  private String fileName;

  /** 文件类型 */
  @Schema(description = "文件类型")
  private String fileType;

  /** 备注 */
  @Schema(description = "备注")
  private String remark;
}

