package com.twinkle.web.domain.assembler;

import com.twinkle.common.utils.StringUtils;
import com.twinkle.web.domain.vo.CacheInfoVO;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/** 仅映射已读取的Redis INFO，不访问Redis或改变清理策略。 */
public final class CacheInfoAssembler {
  /** 不允许实例化。 */
  private CacheInfoAssembler() {}
  /** @param info Redis字符串指标 @param commands Redis命令指标 @param size 当前库键数量
   * @return 固定字段的监控视图 */
  public static CacheInfoVO view(Properties info, Properties commands, Long size) {
    Map<String,String> metrics = null;
    if (info != null) {
      metrics = new LinkedHashMap<>();
      for (var entry : info.entrySet()) {
        if (!(entry.getKey() instanceof String key) || !(entry.getValue() instanceof String value))
          throw new IllegalArgumentException("Redis INFO must contain string metrics");
        metrics.put(key, value);
      }
    }
    var stats = new ArrayList<CacheInfoVO.CommandStat>();
    for (String key : commands.stringPropertyNames()) stats.add(new CacheInfoVO.CommandStat(
        StringUtils.removeStart(key, "cmdstat_"), StringUtils.substringBetween(commands.getProperty(key), "calls=", ",usec")));
    return new CacheInfoVO(metrics, size, stats);
  }
}
