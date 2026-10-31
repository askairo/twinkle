package com.twinkle.activiti.service;

import com.twinkle.common.exception.ServiceException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.activiti.bpmn.model.UserTask;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.stereotype.Service;

/** Parallel user-task rounds; engine task-local history is the sole per-person decision ledger. */
@Service
@RequiredArgsConstructor
public class MultiApprovalService {
  public static final String ROUND = "twinkleRound";
  public static final String MODE = "twinkleApprovalMode";
  public static final String DECISION = "twinkleDecision";
  private final RuntimeService runtime;
  private final TaskService tasks;
  private final RepositoryService repository;
  private final org.activiti.engine.HistoryService history;

  /**
   * @param task active task @return whether its definition is a parallel multi-instance user task
   */
  public boolean isMulti(Task task) {
    var element =
        repository
            .getBpmnModel(task.getProcessDefinitionId())
            .getFlowElement(task.getTaskDefinitionKey());
    return element instanceof UserTask user && user.getLoopCharacteristics() != null;
  }

  /**
   * Reject a blueprint that silently contradicts server-validated per-node business mode or
   * collections.
   *
   * @param key definition key @param variables trusted business variables
   */
  public void validateBindings(String key, java.util.Map<String, Object> variables) {
    var definition =
        repository
            .createProcessDefinitionQuery()
            .processDefinitionKey(key)
            .latestVersion()
            .singleResult();
    if (definition == null) throw new ServiceException("审批流程未部署，请先初始化对应流程。");
    for (var element :
        repository.getBpmnModel(definition.getId()).getMainProcess().getFlowElements()) {
      if (!(element instanceof UserTask task)) continue;
      Object requested = variables.get(task.getId() + "_mode");
      if (requested == null) continue;
      var loop = task.getLoopCharacteristics();
      if (loop == null) {
        if (!"single".equals(requested)) throw new ServiceException("流程节点未配置多人审批，请更新流程定义或改用单人审批。");
        String assignee = task.getAssignee();
        if (assignee != null
            && assignee.startsWith("${")
            && !variables.containsKey(assignee.substring(2, assignee.length() - 1)))
          throw new ServiceException("单人节点办理人变量不存在，请修正流程定义。");
        continue;
      }
      String collection =
          String.valueOf(loop.getInputDataItem()).replace("${", "").replace("}", "");
      Object members = variables.get(collection);
      if (loop.isSequential()
          || !(members instanceof java.util.List<?> list)
          || list.isEmpty()
          || list.size() > 30) throw new ServiceException("多人节点集合变量未正确绑定，请修正定义或人员名单。");
      String condition = String.valueOf(loop.getCompletionCondition()).replaceAll("\\s+", "");
      String mode = requested.toString();
      if ("${nrOfCompletedInstances>=1}".equals(condition)) {
        if (!List.of("single", "any").contains(mode))
          throw new ServiceException("表单会审与流程固定或审配置不一致，请修正定义。");
      } else if ("${nrOfCompletedInstances==nrOfInstances}".equals(condition)) {
        if (!List.of("single", "all").contains(mode))
          throw new ServiceException("表单或审与流程固定会审配置不一致，请修正定义。");
      } else if (!("${" + task.getId() + "_mode=='any'||nrOfCompletedInstances==nrOfInstances}")
          .equals(condition)) {
        throw new ServiceException("多人节点完成条件不属于已支持的会审/或审规则。");
      }
    }
  }

  /**
   * Freeze round/mode onto every newly entered task; repeat calls never rewrite existing snapshots.
   *
   * @param processId owned process instance
   */
  public void snapshot(String processId) {
    List<Task> active = tasks.createTaskQuery().processInstanceId(processId).active().list();
    java.util.Map<String, String> rounds = new java.util.HashMap<>();
    for (Task task : active) {
      String group = groupKey(task);
      Object existing = tasks.getVariableLocal(task.getId(), ROUND);
      if (existing != null) rounds.putIfAbsent(group, existing.toString());
    }
    for (Task task : active) {
      if (tasks.getVariableLocal(task.getId(), ROUND) != null) continue;
      String round =
          rounds.computeIfAbsent(groupKey(task), ignored -> java.util.UUID.randomUUID().toString());
      String mode = "single";
      if (isMulti(task)) {
        Object configured =
            runtime.getVariable(task.getProcessInstanceId(), task.getTaskDefinitionKey() + "_mode");
        UserTask definition =
            (UserTask)
                repository
                    .getBpmnModel(task.getProcessDefinitionId())
                    .getFlowElement(task.getTaskDefinitionKey());
        String condition =
            String.valueOf(definition.getLoopCharacteristics().getCompletionCondition())
                .replaceAll("\\s+", "");
        mode =
            "${nrOfCompletedInstances>=1}".equals(condition)
                ? "any"
                : "${nrOfCompletedInstances==nrOfInstances}".equals(condition)
                    ? "all"
                    : configured == null ? "all" : configured.toString();
        if (!List.of("single", "all", "any").contains(mode))
          throw new ServiceException("审批方式无效，请联系流程管理员。");
      }
      tasks.setVariableLocal(task.getId(), ROUND, round);
      tasks.setVariableLocal(task.getId(), MODE, mode);
    }
  }

  /**
   * Scope grouping is temporary; a parent execution can be reused by later nodes and is not itself
   * a round ID.
   *
   * @param task active task @return node and active execution-scope grouping key
   */
  private String groupKey(Task task) {
    if (!isMulti(task)) return task.getId();
    var execution =
        runtime.createExecutionQuery().executionId(task.getExecutionId()).singleResult();
    return task.getTaskDefinitionKey() + ":" + execution.getParentId();
  }

  /**
   * @param processId authorized process @return all task-local round snapshots, including
   *     active/cancelled
   */
  public java.util.List<org.activiti.engine.history.HistoricTaskInstance> history(
      String processId) {
    return history
        .createHistoricTaskInstanceQuery()
        .processInstanceId(processId)
        .includeTaskLocalVariables()
        .orderByHistoricTaskInstanceStartTime()
        .asc()
        .list();
  }

  /**
   * @param processId authorized process @return task comments with vote/cancellation causes
   */
  public java.util.List<org.activiti.engine.task.Comment> comments(String processId) {
    return tasks.getProcessInstanceComments(processId);
  }

  /**
   * @param task current active task @return same-round active tasks, never tasks from unrelated
   *     branches
   */
  public List<Task> siblings(Task task) {
    Object round = tasks.getVariableLocal(task.getId(), ROUND);
    return tasks
        .createTaskQuery()
        .processInstanceId(task.getProcessInstanceId())
        .active()
        .list()
        .stream()
        .filter(other -> other.getTaskDefinitionKey().equals(task.getTaskDefinitionKey()))
        .filter(
            other ->
                round == null
                    ? other.getId().equals(task.getId())
                    : round.equals(tasks.getVariableLocal(other.getId(), ROUND)))
        .toList();
  }

  /**
   * @param task current task @return whether a passing vote completes this node
   */
  public boolean willAdvance(Task task) {
    return !isMulti(task)
        || "any".equals(tasks.getVariableLocal(task.getId(), MODE))
        || siblings(task).size() == 1;
  }

  /**
   * Record the real vote and explain sibling cancellation before engine completion/jump, in the
   * caller transaction.
   *
   * @param task current verified task @param approve true for passing vote
   */
  public void decide(Task task, boolean approve) {
    tasks.setVariableLocal(task.getId(), DECISION, approve ? "approved" : "rejected");
    if (!approve || willAdvance(task)) {
      for (Task other : siblings(task)) {
        if (other.getId().equals(task.getId())) continue;
        tasks.setVariableLocal(other.getId(), DECISION, "cancelled");
        tasks.addComment(
            other.getId(),
            task.getProcessInstanceId(),
            "cancelReason",
            approve ? "本轮或审已由其他人通过" : "本轮已驳回");
      }
    }
  }
}
