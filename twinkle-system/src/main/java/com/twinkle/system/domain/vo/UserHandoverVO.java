package com.twinkle.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 用户交接记录 VO
 *
 * <p>创建日期: 2025-08-20
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "用户交接记录")
public class UserHandoverVO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建时间")
  private LocalDateTime createTime;

  @Schema(description = "创建人")
  private String createName;

  /** 交接人ID */
  @Schema(description = "交接人ID")
  private Long handoverFrom;

  /** 接收人ID */
  @Schema(description = "接收人ID")
  private Long handoverTo;
}

