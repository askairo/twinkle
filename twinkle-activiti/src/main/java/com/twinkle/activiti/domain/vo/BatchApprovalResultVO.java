package com.twinkle.activiti.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量审批汇总：成功/失败计数与逐条明细，不假装全有或全无。
 *
 * @author twinkle
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "批量审批结果汇总")
public class BatchApprovalResultVO {
  @Schema(description = "成功条数")
  private int successCount;

  @Schema(description = "失败条数")
  private int failCount;

  @Schema(description = "逐条结果明细")
  @Builder.Default
  private List<Item> details = new ArrayList<>();

  /** 单条批量结果。 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Schema(description = "单条审批结果")
  public static class Item {
    @Schema(description = "业务模型")
    private String bizModel;

    @Schema(description = "业务ID")
    private Long bizId;

    @Schema(description = "是否成功")
    private boolean success;

    @Schema(description = "成功提示或失败原因")
    private String message;
  }
}
