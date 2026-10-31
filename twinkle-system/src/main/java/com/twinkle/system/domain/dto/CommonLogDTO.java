package com.twinkle.system.domain.dto;

import com.twinkle.system.domain.CommonLog;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.BeanUtils;

/**
 * 描述: 通用日志 DTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Schema(title = "通用日志")
public record CommonLogDTO(
    @Schema(description = "主键ID") Long id,
    @NotBlank(message = "关键字用于模糊查询 必填")
        @Schema(description = "关键字用于模糊查询", requiredMode = RequiredMode.REQUIRED)
        String search,
    @Schema(description = "业务模块") String bizModel,
    @NotBlank(message = "级别 必填") @Schema(description = "级别", requiredMode = RequiredMode.REQUIRED)
        String level,
    @NotBlank(message = "内容 必填") @Schema(description = "内容", requiredMode = RequiredMode.REQUIRED)
        String content,
    @Schema(description = "异常") String exception) {

  /**
   * DTO TO Entity
   *
   * @return CommonLog
   */
  public CommonLog toEntity() {
    CommonLog commonLog = new CommonLog();
    BeanUtils.copyProperties(this, commonLog);
    return commonLog;
  }
}
