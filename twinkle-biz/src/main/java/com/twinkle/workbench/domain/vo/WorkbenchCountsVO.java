package com.twinkle.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** 本人待办只读响应；otherTodoList为保留的空集合，不开放他人统计。 */
@Schema(description = "当前用户待办计数")
public record WorkbenchCountsVO(
    @Schema(description = "已认证当前用户ID") Long userId,
    @Schema(description = "本人的计数") List<Item> myTodoList,
    @Schema(description = "保留空集合，不开放他人计数") List<Item> otherTodoList) {
  /**
   * @param userId 已认证用户ID
   * @param myTodoList 当前用户计数
   * @param otherTodoList 保留的空集合
   */
  public WorkbenchCountsVO {
    myTodoList = List.copyOf(myTodoList);
    otherTodoList = List.copyOf(otherTodoList);
  }

  @Schema(description = "业务插件返回的白名单计数")
  public record Item(
      @Schema(description = "展示顺序") Integer sn,
      @Schema(description = "业务名称") String businessName,
      @Schema(description = "业务标识") String businessKey,
      @Schema(description = "草稿数") Integer draftCount,
      @Schema(description = "待重申数") Integer reiteratedCount,
      @Schema(description = "待审批数") Integer pendingCount,
      @Schema(description = "待签署数") Integer toBeSignedCount,
      @Schema(description = "待履行数") Integer toBeFulfilledCount,
      @Schema(description = "过期SKU数") Integer overdueSkuCount,
      @Schema(description = "待样品数") Integer pendingSampleCount,
      @Schema(description = "待确认数") Integer pendingConfirmerCount,
      @Schema(description = "待封样数") Integer pendingSealingCount,
      @Schema(description = "待清理数") Integer pendingCleanerCount,
      @Schema(description = "待补充数") Integer toBeSupplemented,
      @Schema(description = "待验收数") Integer pendingAcceptance,
      @Schema(description = "待选择数") Integer pendingSelected,
      @Schema(description = "待装柜数") Integer pendingContainerLoading,
      @Schema(description = "其他待处理数") Integer pending,
      @Schema(description = "插件数据类型") Integer dataType) {}
}
