package com.twinkle.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * 描述: 通用日志详情 VO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Schema(title = "通用日志详情")
public record CommonLogDetailVO(
    @Schema(description = "主键ID") Long id,
    @Schema(description = "关键字用于模糊查询") String search,
    @Schema(description = "业务模块") String bizModel,
    @Schema(description = "级别") String level,
    @Schema(description = "内容") String content,
    @Schema(description = "异常") String exception,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") @Schema(description = "创建时间")
        LocalDateTime createTime,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") @Schema(description = "创建时间")
        LocalDateTime updateTime) {}
