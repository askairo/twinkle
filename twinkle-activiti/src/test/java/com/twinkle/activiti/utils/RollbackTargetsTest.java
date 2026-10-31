package com.twinkle.activiti.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;
import java.util.Map;
import org.activiti.engine.history.HistoricTaskInstance;
import org.junit.jupiter.api.Test;

/** 验证历史节点规则，不连接 Spring 或外部数据库。 */
class RollbackTargetsTest {
  /** 已办理前置节点按完成时间倒序去重。 */
  @Test
  void selectsOnlyCompletedHistoricalPredecessors() {
    List<HistoricTaskInstance> history =
        List.of(
            history("apply", "starter", 1000L, null),
            history("review", "reviewer", 3000L, null),
            history("review", "reviewer", 2000L, null),
            history("current", "reviewer", 4000L, null),
            history("future", "reviewer", 5000L, null),
            history("skipped", null, 6000L, null),
            history("deleted", "reviewer", 7000L, "jump"),
            history("unknown", "reviewer", 8000L, null));
    assertEquals(
        List.of("review", "apply"),
        RollbackTargets.select(
            "current",
            3,
            history,
            Map.of(
                "apply", 1, "review", 2, "current", 3, "future", 4, "skipped", 2, "deleted", 2)));
  }

  /** 未完成、空白审批人、空历史不产生可驳回目标。 */
  @Test
  void rejectsUnfinishedAndUnassignedTasks() {
    assertEquals(
        List.of(),
        RollbackTargets.select(
            "current",
            3,
            List.of(history("review", " ", 1000L, null), history("review", "reviewer", null, null)),
            Map.of("review", 2, "current", 3)));
    assertEquals(List.of(), RollbackTargets.select("current", 3, null, Map.of()));
  }

  /**
   * 创建隔离的历史任务替身。
   *
   * @param key 节点标识
   * @param assignee 审批人
   * @param endTime 完成时间
   * @param reason 删除原因
   * @return 历史任务
   */
  private static HistoricTaskInstance history(
      String key, String assignee, Long endTime, String reason) {
    HistoricTaskInstance task = mock(HistoricTaskInstance.class);
    when(task.getTaskDefinitionKey()).thenReturn(key);
    when(task.getAssignee()).thenReturn(assignee);
    when(task.getEndTime()).thenReturn(endTime == null ? null : new Date(endTime));
    when(task.getDeleteReason()).thenReturn(reason);
    return task;
  }
}
