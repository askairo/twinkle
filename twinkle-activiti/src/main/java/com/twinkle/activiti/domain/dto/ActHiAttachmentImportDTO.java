package com.twinkle.activiti.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * 描述: 流程审批附件 ImportDTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程审批附件导入")
@ExcelIgnoreUnannotated
public class ActHiAttachmentImportDTO {

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String id;

  /** $column.columnComment */
  @ExcelProperty("rev")
  @Schema(description = "${column.columnComment}")
  private Long rev;

  /** $column.columnComment */
  @ExcelProperty("userId")
  @Schema(description = "${column.columnComment}")
  private String userId;

  /** $column.columnComment */
  @ExcelProperty("name")
  @Schema(description = "${column.columnComment}")
  private String name;

  /** $column.columnComment */
  @ExcelProperty("description")
  @Schema(description = "${column.columnComment}")
  private String description;

  /** $column.columnComment */
  @ExcelProperty("type")
  @Schema(description = "${column.columnComment}")
  private String type;

  /** $column.columnComment */
  @ExcelProperty("taskId")
  @Schema(description = "${column.columnComment}")
  private String taskId;

  /** $column.columnComment */
  @ExcelProperty("procInstId")
  @Schema(description = "${column.columnComment}")
  private String procInstId;

  /** $column.columnComment */
  @ExcelProperty("url")
  @Schema(description = "${column.columnComment}")
  private String url;

  /** $column.columnComment */
  @ExcelProperty("contentId")
  @Schema(description = "${column.columnComment}")
  private String contentId;

  /** $column.columnComment */
  @ExcelProperty("time")
  @Schema(description = "${column.columnComment}")
  private LocalDateTime time;

}

