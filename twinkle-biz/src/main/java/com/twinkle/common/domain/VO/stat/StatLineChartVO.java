package com.twinkle.common.domain.VO.stat;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 折线图 VO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "折线图 VO")
public class StatLineChartVO {

  @Schema(description = "x轴数据")
  private List<String> xAxisDatas;

  @Schema(description = "y轴数据")
  private List<YAxisData> yAxisDatas;

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  @Schema(description = "折线图 YAxisVO")
  public static class YAxisData {

    @Schema(description = "y轴数据类型key")
    private String key;

    @Schema(description = "y轴数据")
    private List<YAxisPointData> values;
  }

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  @Schema(description = "折线图 YAxisPointData")
  public static class YAxisPointData {

    private String message;

    private String value;
  }
}

