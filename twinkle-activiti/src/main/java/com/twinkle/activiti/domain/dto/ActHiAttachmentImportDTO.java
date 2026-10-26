package com.twinkle.activiti.domain.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.twinkle.common.annotation.Excel;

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
public class ActHiAttachmentImportDTO {

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String id;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private Long rev;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private String userId;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private String name;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private String description;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private String type;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private String taskId;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private String procInstId;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private String url;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private String contentId;

  /** $column.columnComment */
  @Excel(name = "${comment}", dictType = "$column.readConverterDict()", comboReadDict = true)
  @Schema(description = "${column.columnComment}")
  private LocalDateTime time;

}

