package com.twinkle.web.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/** 固定监控字段；info是真正动态的Redis字符串指标字典，而非任意响应扩展口。 */
@Schema(title = "缓存监控信息")
public record CacheInfoVO(
    @Schema(description = "Redis INFO字符串指标，键由Redis提供") Map<String, String> info,
    @Schema(description = "当前库键数量") Long dbSize,
    @Schema(description = "命令调用次数") List<CommandStat> commandStats) {
  /** Redis命令图表条目，value保持历史字符串形式。 */
  public record CommandStat(
      @Schema(description = "命令名称") String name,
      @Schema(description = "调用次数原字符串，未知时为空") String value) {}
}
