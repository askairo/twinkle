package com.twinkle.activiti.domain.assembler;

import com.twinkle.activiti.domain.Workflow;
import com.twinkle.common.core.domain.entity.SysUser;
import java.util.List;
import java.util.stream.Collectors;
import org.activiti.engine.task.Task;

/**
 * Pure projection of active engine tasks and validated user snapshots to workflow summary fields.
 */
public final class WorkflowApproverAssembler {
  /** No instances. */
  private WorkflowApproverAssembler() {}

  /**
   * @param workflow workflow summary @param tasks active tasks in the supported node @param users
   *     canonical active users
   */
  public static void apply(Workflow workflow, List<Task> tasks, List<SysUser> users) {
    workflow.setApproverBy(
        users.stream().map(SysUser::getUserName).collect(Collectors.joining(",")));
    workflow.setApproverName(
        users.stream().map(SysUser::getNickName).collect(Collectors.joining(",")));
    workflow.setApproverId(
        users.stream()
            .map(user -> String.valueOf(user.getUserId()))
            .collect(Collectors.joining(",")));
    workflow.setCurrentNodeKey(tasks.isEmpty() ? "" : tasks.get(0).getTaskDefinitionKey());
    workflow.setCurrentNodeName(tasks.isEmpty() ? "" : tasks.get(0).getName());
  }
}
