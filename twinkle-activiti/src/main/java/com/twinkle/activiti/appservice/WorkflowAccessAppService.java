package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.service.IWorkflowService;
import com.twinkle.activiti.utils.ProcessHelper;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.activiti.engine.task.Task;
import org.springframework.stereotype.Service;

/** 通用流程的服务端数据权限，不能用前端按钮显示代替。 */
@Service
@RequiredArgsConstructor
public class WorkflowAccessAppService {
  private final IWorkflowService workflows;
  private final org.springframework.beans.factory.ObjectProvider<WorkflowReadPolicy> readPolicies;

  /**
   * Serialize process decisions before any repeatable-read snapshot in the caller transaction.
   *
   * @param model business model @param id business id
   */
  public void lockWorkflow(String model, Long id) {
    workflows.lockApproval(model, id);
  }

  /**
   * 查询申请人、当前/历史办理人可读的流程。
   *
   * @param bizModel 业务模型
   * @param bizId 业务主键
   * @return 已授权流程
   */
  public Workflow requireReadable(String bizModel, Long bizId) {
    Workflow workflow = workflows.getOne(bizModel, bizId);
    if (workflow == null) throw new ServiceException("流程尚未发起，请先提交申请。");
    boolean allowed =
        SecurityUtils.isAdmin(SecurityUtils.getUserId())
            || SecurityUtils.getUserId().equals(workflow.getApplicantId())
            || ProcessHelper.getHistoryService()
                    .createHistoricTaskInstanceQuery()
                    .processInstanceId(workflow.getProcInstId())
                    .taskAssignee(SecurityUtils.getUsername())
                    .count()
                > 0;
    // 使用实际记录身份匹配策略，不能让数据库等价的请求别名跳过业务读授权。
    var policies =
        readPolicies
            .orderedStream()
            .filter(policy -> policy.model().equals(workflow.getBizModel()))
            .toList();
    if (policies.size() > 1) throw new ServiceException("业务流程读授权配置重复，请联系管理员。", 403);
    if (!policies.isEmpty()) allowed = policies.getFirst().canRead(bizId);
    if (!allowed) throw new ServiceException("当前账号无权查看该流程。", 403);
    return workflow;
  }

  /**
   * 校验当前用户确实有可办理任务，不允许伪造 assignee。
   *
   * @param bizModel 业务模型
   * @param bizId 业务主键
   * @return 当前用户的活动任务
   */
  public Task requireTask(String bizModel, Long bizId) {
    return requireTask(bizModel, bizId, null);
  }

  /**
   * @param bizModel business model @param bizId business id @param taskId expected task, optional
   *     for legacy single tasks @return owned active task
   */
  public Task requireTask(String bizModel, Long bizId, String taskId) {
    Workflow workflow = requireReadable(bizModel, bizId);
    var matches =
        ProcessHelper.getTaskService()
            .createTaskQuery()
            .processInstanceId(workflow.getProcInstId())
            .taskAssignee(SecurityUtils.getUsername())
            .active()
            .list()
            .stream()
            .filter(task -> taskId == null || taskId.isBlank() || taskId.equals(task.getId()))
            .toList();
    if (matches.size() != 1) throw new ServiceException("任务已办结、已取消或不属于您，请刷新审批进度。", 403);
    return matches.get(0);
  }
}
