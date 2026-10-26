package com.twinkle.activiti.domain.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.activiti.domain.ActHiAttachment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * 描述: 流程审批附件 DTO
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
public class ActHiAttachmentDTO {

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

  /**
   * DTO TO Entity
   *
   * @return ActHiAttachment
   */
  public ActHiAttachment toEntity() {
    ActHiAttachment actHiAttachment = new ActHiAttachment();
    BeanUtils.copyProperties(this, actHiAttachment);
    return actHiAttachment;
  }
}

