package com.twinkle.activiti.utils;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.activiti.bpmn.model.UserTask;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.task.Task;

/** Twinkle 历史驳回目标查询与规则；不允许跳向未办理或后续节点。 */
public final class RollbackTargets {
  /** 工具类不允许实例化。 */
  private RollbackTargets() {}

  /**
   * 查询当前审批人任务之前已办理的节点。
   *
   * @param instanceId 当前流程实例
   * @param current 已校验审批权限的当前任务，避免并行任务取错节点
   * @return 最近办理优先、去重的节点标识
   */
  public static List<String> find(String instanceId, Task current) {
    if (instanceId == null || current == null) {
      return Collections.emptyList();
    }
    Map<String, Integer> sequence =
        ProcessHelper.getUserTasksByProcessInstanceId(instanceId).stream()
            .collect(
                Collectors.toMap(
                    UserTask::getId,
                    task -> ProcessHelper.getTaskSn(task.getExtensionElements(), task.getFormKey()),
                    (a, b) -> a));
    Integer currentSn = sequence.get(current.getTaskDefinitionKey());
    if (currentSn == null) {
      return Collections.emptyList();
    }
    List<HistoricTaskInstance> history =
        ProcessHelper.getHistoryService()
            .createHistoricTaskInstanceQuery()
            .processInstanceId(instanceId)
            .taskCreatedBefore(current.getCreateTime())
            .finished()
            .list();
    return select(current.getTaskDefinitionKey(), currentSn, history, sequence);
  }

  /**
   * 从同一实例的历史中筛选允许的驳回目标。
   *
   * @param currentKey 当前节点
   * @param currentSn 当前节点序号
   * @param history 已完成历史任务
   * @param sequence 定义中的节点序号
   * @return 最近完成优先，排除跳转删除、未办理、当前和后续节点
   */
  static List<String> select(
      String currentKey,
      int currentSn,
      List<HistoricTaskInstance> history,
      Map<String, Integer> sequence) {
    if (history == null || sequence == null || sequence.isEmpty()) {
      return Collections.emptyList();
    }
    return history.stream()
        .filter(task -> task.getEndTime() != null && task.getDeleteReason() == null)
        .filter(task -> task.getAssignee() != null && !task.getAssignee().isBlank())
        .filter(task -> !Objects.equals(currentKey, task.getTaskDefinitionKey()))
        .filter(
            task ->
                sequence.getOrDefault(task.getTaskDefinitionKey(), Integer.MAX_VALUE) < currentSn)
        .sorted(Comparator.comparing(HistoricTaskInstance::getEndTime).reversed())
        .map(HistoricTaskInstance::getTaskDefinitionKey)
        .distinct()
        .collect(Collectors.toList());
  }
}
