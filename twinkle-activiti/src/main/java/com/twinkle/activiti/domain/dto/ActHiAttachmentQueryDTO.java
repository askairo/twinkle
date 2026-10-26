package com.twinkle.activiti.domain.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 流程审批附件 QueryDTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程审批附件")
public class ActHiAttachmentQueryDTO {

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String id;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private Long rev;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String userId;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String name;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String description;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String type;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String taskId;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String procInstId;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String url;

  /** $column.columnComment */
  @Schema(description = "${column.columnComment}")
  private String contentId;

  /** $column.columnComment */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "${column.columnComment}")
  private LocalDateTime time;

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

