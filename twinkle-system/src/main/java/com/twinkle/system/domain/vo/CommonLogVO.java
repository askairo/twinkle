package com.twinkle.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 通用日志 VO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "通用日志")
public class CommonLogVO {

  @Schema(description = "主键ID")
  private Long id;


  @Schema(description = "查询用于模糊查询")
  private String search;


  @Schema(description = "业务模块")
  private String bizModel;


  @Schema(description = "级别")
  private String level;


  @Schema(description = "内容")
  private String content;


  @Schema(description = "异常")
  private String exception;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建时间")
  private LocalDateTime createTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "更新时间")
  private LocalDateTime updateTime;
}

