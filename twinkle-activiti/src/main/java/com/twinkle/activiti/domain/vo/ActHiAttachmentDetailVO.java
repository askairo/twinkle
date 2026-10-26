package com.twinkle.activiti.domain.vo;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 流程审批附件详情 VO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程审批附件详情")
public class ActHiAttachmentDetailVO {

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

}

