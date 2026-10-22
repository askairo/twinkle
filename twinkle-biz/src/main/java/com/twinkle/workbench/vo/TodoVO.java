package com.twinkle.workbench.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Objects;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 待办VO */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "任务统计数，包括待重审条数和待审批条数。")
public class TodoVO {

  @Schema(description = "序号")
  private Integer sn;

  @Schema(description = "业务名称")
  private String businessName;

  @Schema(description = "业务标志")
  private String businessKey;

  @Schema(description = "待提交条数")
  private Integer draftCount;

  @Schema(description = "待重审条数")
  private Integer reiteratedCount;

  @Schema(description = "待审批条数")
  private Integer pendingCount;

  @Schema(description = "待下单条数")
  private Integer toBeSignedCount;

  @Schema(description = "待到货条数")
  private Integer toBeFulfilledCount;

  @Schema(description = "逾期SKU条数")
  private Integer overdueSkuCount;

  @Schema(description = "待交样")
  private Integer pendingSampleCount;

  @Schema(description = "待确样")
  private Integer pendingConfirmerCount;

  @Schema(description = "待封存")
  private Integer pendingSealingCount;

  @Schema(description = "待清理")
  private Integer pendingCleanerCount;

  @Schema(description = "待补充")
  private Integer toBeSupplemented;

  @Schema(description = "待验收")
  private Integer pendingAcceptance;

  @Schema(description = "待确定")
  private Integer pendingSelected;

  @Schema(description = "待装柜")
  private Integer pendingContainerLoading;

  @Schema(description = "待处理")
  private Integer pending;

  @Schema(description = "数据类型 0-自己 1-他人")
  private Integer dataType;

  /**
   * 判断待办条数是否不为空
   *
   * @param todoVO todoVO
   * @return boolean
   */
  public static boolean areCountsNotNull(TodoVO todoVO) {
    return todoVO != null
        && Stream.of(
                todoVO.getPendingCount(),
                todoVO.getReiteratedCount(),
                todoVO.getToBeSignedCount(),
                todoVO.toBeFulfilledCount,
                todoVO.pendingSampleCount,
                todoVO.pendingConfirmerCount,
                todoVO.pendingSealingCount,
                todoVO.pendingCleanerCount,
                todoVO.toBeSupplemented,
                todoVO.pendingAcceptance,
                todoVO.pendingSelected,
                todoVO.pendingContainerLoading,
                todoVO.pending)
            .anyMatch(Objects::nonNull);
  }

  public String getMyTodoMessage() {
    StringBuilder message = new StringBuilder();
    message.append(buildDingTalkMessage("待提交", draftCount));
    message.append(buildDingTalkMessage("待审批", pendingCount));
    message.append(buildDingTalkMessage("待下单", toBeSignedCount));
    message.append(buildDingTalkMessage("待到货", toBeFulfilledCount));
    message.append(buildDingTalkMessage("逾期SKU", overdueSkuCount));
    message.append(buildDingTalkMessage("待交样", pendingSampleCount));
    message.append(buildDingTalkMessage("待确样", pendingConfirmerCount));
    message.append(buildDingTalkMessage("待封存", pendingSealingCount));
    message.append(buildDingTalkMessage("待清理", pendingCleanerCount));
    message.append(buildDingTalkMessage("待补充", toBeSupplemented));
    message.append(buildDingTalkMessage("待验收", pendingAcceptance));
    message.append(buildDingTalkMessage("待确定", pendingSelected));
    message.append(buildDingTalkMessage("待装柜", pendingContainerLoading));
    message.append(buildDingTalkMessage("待处理", pending));
    return message.toString();
  }

  public String buildDingTalkMessage(String todoName, Integer todoCount) {
    if (todoCount != null && todoCount > 0) {
      String template = "- **%s**：%s **【%d】**  \n";
      return String.format(template, businessName, todoName, todoCount);
    }
    return "";
  }
}

