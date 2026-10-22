package com.twinkle.activiti.appservice;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.constants.ProcessStatus;
import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.ApprovalInfoDTO;
import com.twinkle.activiti.domain.dto.HandoverInfoDTO;
import com.twinkle.activiti.domain.dto.StartWorkflowDTO;
import com.twinkle.activiti.service.DynamicJumpCmd;
import com.twinkle.activiti.service.IWorkflowService;
import com.twinkle.activiti.utils.ProcessHelper;
import com.twinkle.activiti.utils.RollbackTargets;
import com.twinkle.common.core.domain.entity.SysDictData;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.system.service.ISysDictTypeService;
import com.twinkle.system.service.ISysUserService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.*;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.runtime.Execution;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 流程处理包括发起流程，执行流程，驳回流程 */
@Slf4j
@Service
public class ProcessAppServiceImpl implements IProcessAppService {
  @Autowired private ISysDictTypeService dictTypeService;
  @Autowired private IWorkflowService workflowService;
  @Autowired private ISysUserService userService;
  @Autowired private WorkflowAppService workflowAppService;
  @Autowired private IProcessQueryAppService processQueryAppService;

  @Override
  public String submit(StartWorkflowDTO startWorkflowDTO) {
    // 检查是否已发起过流程
    boolean existed = workflowService.checkExistedWorkflow(startWorkflowDTO.getBizModel(), startWorkflowDTO.getBizId());
    Assert.isFalse(existed, "发起流程失败，该单据已存在流程，不能重复发起流程。");
    // 设置申请人
    String applicant = (String) startWorkflowDTO.getVariables().get(ProcessConstants.APPLICANT_ASSIGNEE_VARIABLE);
    if (applicant == null || applicant.isEmpty()) {
      startWorkflowDTO.getVariables().put(ProcessConstants.APPLICANT_ASSIGNEE_VARIABLE, SecurityUtils.getUsername());
    }
    // 发起流程
    String processInstanceId =
        this.doSubmit(
            startWorkflowDTO.getProcessDefinitionKey(),
            startWorkflowDTO.getBusinessKey(),
            startWorkflowDTO.getVariables());
    // 添加流程信息
    addWorkflowInfo(processInstanceId, startWorkflowDTO);
    return processInstanceId;
  }

  @Override
  public void approval(ApprovalInfo2DTO approvalInfo2DTO) {
    // 查询流程信息
    Workflow workflow = workflowService.getOne(approvalInfo2DTO.getBizModel(), approvalInfo2DTO.getBizId());
    Assert.notNull(workflow, "找不到流程信息，请确认是否发起流程。");
    ApprovalInfoDTO approvalInfoDTO = approvalInfo2DTO.toApprovalInfoDTO();
    approvalInfoDTO.setProcessInstanceId(workflow.getProcInstId());
    // 提交审批
    doApproval(approvalInfoDTO);
    // 回写流程信息
    updateWorkflowInfo(workflow.getProcInstId());
  }

  @Override
  public void rollback(ApprovalInfo2DTO approvalInfo2DTO) {
    // 查询流程信息
    Workflow workflow = workflowService.getOne(approvalInfo2DTO.getBizModel(), approvalInfo2DTO.getBizId());
    Assert.notNull(workflow, "找不到流程信息，请确认是否发起流程。");
    List<Task> tasks =
        ProcessHelper.getTaskService()
            .createTaskQuery()
            .processInstanceId(workflow.getProcInstId())
            .taskAssignee(SecurityUtils.getUsername())
            .list();
    Assert.notEmpty(tasks, "您不是当前的审批人，无权限审批。");
    // 构建参数
    ApprovalInfoDTO approvalInfoDTO = approvalInfo2DTO.toApprovalInfoDTO();
    approvalInfoDTO.setProcessInstanceId(workflow.getProcInstId());
    // 提交退回
    doRollback(approvalInfoDTO);
    // 回写流程信息
    updateWorkflowInfo(workflow.getProcInstId());
  }

  @Override
  public void invalid(ApprovalInfo2DTO approvalInfo2DTO) {
    // 数据校验
    Workflow workflow = workflowService.getOne(approvalInfo2DTO.getBizModel(), approvalInfo2DTO.getBizId());
    Assert.notNull(workflow, "找不到流程信息，请确认是否发起流程。");
    Assert.isTrue(!ObjectUtil.equal(workflow.getWorkflowStatus(), ProcessStatus.INVALID.getCode()), "流程已是作废，请勿重复提交");

    if (!ObjectUtil.equal(workflow.getWorkflowStatus(), ProcessStatus.APPROVED.getCode())) {
      Assert.isTrue(workflow.getApplicantId().equals(SecurityUtils.getUserId()), "您不是当前的申请人，无权限作废");
      // 获取流程引擎实例
      ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
      RuntimeService runtimeService = processEngine.getRuntimeService();
      // 作废流程实例
      runtimeService.deleteProcessInstance(workflow.getProcInstId(), "流程被作废");
    }
    // 作废业务流程信息
    workflowAppService.invalidWorkflow(approvalInfo2DTO);
  }

  @Override
  public void handover(HandoverInfoDTO handoverInfoDTO) {
    List<Task> tasks =
        ProcessHelper.getTaskService()
            .createTaskQuery()
            .processInstanceId(handoverInfoDTO.procInstId())
            .taskAssignee(handoverInfoDTO.handoverFrom())
            .active()
            .list();
    if (CollectionUtil.isNotEmpty(tasks)) {
      for (Task task : tasks) {
        log.info("修改当前审批人：{},{}", task.getId(), handoverInfoDTO.handoverTo());
        ProcessHelper.getTaskService().setAssignee(task.getId(), handoverInfoDTO.handoverTo());
      }
    }
    List<ProcessInstance> processInstances =
        ProcessHelper.getRuntimeService().createProcessInstanceQuery().active().list();
    if (CollectionUtil.isNotEmpty(processInstances)) {
      for (ProcessInstance processInstance : processInstances) {
        updateVariableAssigneeAfterTaskSn(
            processInstance.getProcessInstanceId(), handoverInfoDTO.handoverFrom(), handoverInfoDTO.handoverTo());
      }
    }
  }

  private void updateVariableAssigneeAfterTaskSn(String processInstanceId, String oldValue, String newValue) {
    List<Execution> executions =
        ProcessHelper.getRuntimeService().createExecutionQuery().processInstanceId(processInstanceId).list();
    executions.forEach(
        execution -> {
          Map<String, VariableInstance> variableInstances =
              ProcessHelper.getRuntimeService().getVariableInstances(execution.getId());
          for (VariableInstance variableInstance : variableInstances.values()) {
            if (variableInstance == null) return;
            List<String> values = ProcessHelper.convertVariableInstance(variableInstance);
            if (values.contains(oldValue)) {
              if ("json".equals(variableInstance.getTypeName())) {
                List<String> newValues =
                    values.stream()
                        .map(value -> oldValue.equals(value) ? newValue : value)
                        .collect(Collectors.toList());
                log.info("更新流程变量：执行ID：{},名称：{},值：{}", execution.getId(), variableInstance.getName(), newValues);
                ProcessHelper.getRuntimeService().setVariable(execution.getId(), variableInstance.getName(), newValues);
              } else {
                log.info("更新流程变量：执行ID：{},名称：{},值：{}", execution.getId(), variableInstance.getName(), newValue);
                ProcessHelper.getRuntimeService().setVariable(execution.getId(), variableInstance.getName(), newValue);
              }
            }
          }
        });
  }

  /**
   * 启动流程并启用 BPMN 表达式跳过。
   * @param processDefinitionKey 已部署流程标识
   * @param businessKey 业务关联标识
   * @param variables 经过业务校验的流程变量
   * @return 流程实例标识
   */
  private String doSubmit(String processDefinitionKey, String businessKey, Map<String, Object> variables) {
    // 内部流程变量
    Map<String, Object> variables_ = new HashMap<>();
    // 1:得到ProcessEngine对象
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    // 2:获取RuntimeService服务
    RuntimeService runtimeService = engine.getRuntimeService();
    List<SysDictData> list = dictTypeService.selectDictDataByType(ProcessConstants.DICT_TYPE_WORKFLOW_ROLE);
    /*获取字典的工作流角色信息放到流程变量里*/
    list.forEach(
        sysDictData -> {
          variables_.put(sysDictData.getDictLabel(), sysDictData.getDictValue());
        });
    // 添加方法参数variables放到到内部流程变量，原来相同key的会被覆盖
    if (variables != null && !variables.isEmpty()) {
      variables_.putAll(variables);
    }
    variables_.put(ProcessConstants._ACTIVITI_SKIP_EXPRESSION_ENABLED, Boolean.TRUE);
    // 3:根据KEY启动流程实例
    ProcessInstance processInstance =
        runtimeService.startProcessInstanceByKey(processDefinitionKey, businessKey, variables_);

    /*流程提交后如果是申请人发起节点（task_applicant_node）就继续往下走*/
    Task task = ProcessHelper.getCurrentTaskByProcessInstanceId(processInstance.getProcessInstanceId());
    if (task != null && ProcessConstants.TASK_APPLY_NODE.equals(task.getTaskDefinitionKey())) {
      engine.getTaskService().complete(task.getId());
    }
    return processInstance.getId();
  }

  public void doApproval(ApprovalInfoDTO approvalInfoDTO) {
    List<Task> tasks =
        ProcessHelper.getTaskService()
            .createTaskQuery()
            .processInstanceId(approvalInfoDTO.getProcessInstanceId())
            .taskAssignee(approvalInfoDTO.getAssignee())
            .list();
    Assert.notEmpty(tasks, "您不是当前的审批人，无权限审批。");
    /* 提交审批时更新最新流程变量--start */
    Map<String, Object> variables_ = new HashMap<>();
    List<SysDictData> list = dictTypeService.selectDictDataByType(ProcessConstants.DICT_TYPE_WORKFLOW_ROLE);
    /*获取字典的工作流角色信息放到流程变量里*/
    list.forEach(
        sysDictData -> {
          variables_.put(sysDictData.getDictLabel(), sysDictData.getDictValue());
        });
    // 添加方法参数variables放到到内部流程变量，原来相同key的会被覆盖
    if (approvalInfoDTO.getVariables() != null && !approvalInfoDTO.getVariables().isEmpty()) {
      variables_.putAll(approvalInfoDTO.getVariables());
    }
    /* 提交审批时更新最新流程变量--end */
    Task task = tasks.get(0);
    log.info("提交审批 当前任务 name:{},taskId:{}", task.getName(), task.getId());
    addComment(approvalInfoDTO, task.getId());
    ProcessHelper.getTaskService().complete(task.getId(), variables_, Boolean.FALSE);
  }

  /**
   * 驳回最近历史节点或指定的已办理前置节点。
   * @param approvalInfoDTO 当前审批人及目标节点
   */
  public void doRollback(ApprovalInfoDTO approvalInfoDTO) {
    // 查找当前任务
    Task currentTask =
        ProcessHelper.findCurrentTask(approvalInfoDTO.getProcessInstanceId(), approvalInfoDTO.getAssignee());

    Assert.notNull(currentTask, "当前没有可办理的任务，请刷新流程后重试。");
    List<String> allowedTargets = RollbackTargets.find(approvalInfoDTO.getProcessInstanceId(), currentTask);
    Assert.notEmpty(allowedTargets, "当前任务没有可驳回的历史节点，请确认流程记录。");
    String toTaskDefinitionKey = approvalInfoDTO.getToTaskDefinitionKey();
    if (StringUtils.isBlank(toTaskDefinitionKey)) {
      toTaskDefinitionKey = allowedTargets.get(0);
    }
    Assert.isTrue(allowedTargets.contains(toTaskDefinitionKey),
        "目标不是当前流程已办理的前置节点，请刷新历史节点后重新选择。");
    addComment(approvalInfoDTO, currentTask.getId());
    log.info("流程跳转： 当前节点:{},目标节点:{}", currentTask.getTaskDefinitionKey(), toTaskDefinitionKey);
    // 调用流程跳转方法
    this.jump(approvalInfoDTO.getProcessInstanceId(), currentTask.getTaskDefinitionKey(), toTaskDefinitionKey);
  }

  private void addComment(ApprovalInfoDTO approvalInfoDTO, String taskId) {
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    // 做任务申请 也需要通过 TaskService 来实现
    TaskService taskService = engine.getTaskService();
    String processInstanceId = approvalInfoDTO.getProcessInstanceId();
    // 添加附件
    if (approvalInfoDTO.getAttachments() != null) {
      approvalInfoDTO
          .getAttachments()
          .forEach(
              attachmentDTO -> {
                taskService.createAttachment(
                    attachmentDTO.getType(),
                    taskId,
                    processInstanceId,
                    attachmentDTO.getFileName(),
                    attachmentDTO.getDescription(),
                    attachmentDTO.getFileId());
              });
    }
    /*增加审批备注*/
    if (StringUtils.isNoneBlank(approvalInfoDTO.getRemark())) {
      taskService.addComment(taskId, processInstanceId, "comment", approvalInfoDTO.getRemark());
    }
    /*审批意见state保存一条备注记录，用于历史审批记录使用。*/
    if (approvalInfoDTO.getState() != null) {
      taskService.addComment(taskId, processInstanceId, "state", approvalInfoDTO.getState().toString());
    }
    // 若变量为空则不处理，并且仅记录长度不超过 4000 的内容
    if (StrUtil.isNotBlank(approvalInfoDTO.getBkVariables()) && approvalInfoDTO.getBkVariables().length() <= 4000) {
      taskService.addComment(taskId, processInstanceId, "variables", approvalInfoDTO.getBkVariables());
    }
  }

  /**
   * 添加流程信息
   *
   * @param processInstanceId 流程实例ID
   * @param startWorkflowDTO 流程发起信息
   */
  private void addWorkflowInfo(String processInstanceId, StartWorkflowDTO startWorkflowDTO) {
    Workflow workflow =
        Optional.ofNullable(workflowService.getOne(startWorkflowDTO.getBizModel(), startWorkflowDTO.getBizId()))
            .orElse(new Workflow());
    // 查询当前代办
    List<Task> currentTasks = ProcessHelper.getCurrentTasksByProcessInstanceId(processInstanceId);
    // 设置待审批人相关信息
    setApproverData(currentTasks, workflow);
    // 设置业务状态
    workflow.setWorkflowStatus(
        ProcessHelper.isProcessInstanceEnded(processInstanceId)
            ? ProcessStatus.APPROVED.getCode()
            : ProcessStatus.PENDING_APPROVAL.getCode());
    // 设置其他基础信息
    workflow.setProcInstId(processInstanceId);
    workflow.setBizId(startWorkflowDTO.getBizId());
    workflow.setBizModel(startWorkflowDTO.getBizModel());
    workflow.setApplicant(SecurityUtils.getUsername());
    workflow.setApplicantId(SecurityUtils.getUserId());
    workflow.setApplicantName(SecurityUtils.getNickName());
    workflow.setApplyDept(SecurityUtils.getLoginUser().getUser().getDept().getDeptName());
    workflow.setApplyTime(LocalDateTime.now());
    workflowService.saveOrUpdate(workflow);
  }

  /**
   * 审批通过或者驳回后回写数据到公共流程表
   *
   * @param processInstanceId 流程实例
   */
  private void updateWorkflowInfo(String processInstanceId) {
    Workflow workflow = workflowService.getOne(processInstanceId);
    List<Task> currentTasks = ProcessHelper.getCurrentTasksByProcessInstanceId(processInstanceId);
    // 设置待审批人相关信息
    setApproverData(currentTasks, workflow);
    // 设置已审批人相关信息
    workflow.setApprovedId(SecurityUtils.getUserId());
    workflow.setApprovedBy(SecurityUtils.getUsername());
    workflow.setApprovedName(SecurityUtils.getNickName());
    workflow.setApprovedTime(LocalDateTime.now());
    // 设置状态
    workflow.setWorkflowStatus(
        ProcessHelper.isProcessInstanceEnded(processInstanceId)
            ? ProcessStatus.APPROVED.getCode()
            : ProcessHelper.getWorkflowStatus(
                currentTasks.get(0).getTaskDefinitionKey(), workflow.getWorkflowStatus()));
    // 更新数据
    workflowService.updateById(workflow);
  }

  /**
   * 设置待审批人相关信息 跟状态无关，只关心当前的代办任务 更新为最新的代办任务对应的受理人信息即可
   *
   * @param currentTasks 当前任务列表
   * @param workflow 流程数据
   */
  private void setApproverData(List<Task> currentTasks, Workflow workflow) {
    if (CollectionUtil.isNotEmpty(currentTasks)) {
      String[] userNames = currentTasks.stream().map(Task::getAssignee).toArray(String[]::new);
      List<SysUser> tempUsers = userService.selectUserByUserNames(userNames);
      if (CollectionUtil.isNotEmpty(tempUsers)) {
        String approverId = StrUtil.join(",", tempUsers.stream().map(SysUser::getUserId).collect(Collectors.toList()));
        String approverName =
            StrUtil.join(",", tempUsers.stream().map(SysUser::getNickName).collect(Collectors.toList()));
        String approverBy =
            StrUtil.join(",", tempUsers.stream().map(SysUser::getUserName).collect(Collectors.toList()));
        workflow.setApproverBy(approverBy);
        workflow.setApproverName(approverName);
        workflow.setApproverId(approverId);
      }
      workflow.setCurrentNodeKey(currentTasks.get(0).getTaskDefinitionKey());
      workflow.setCurrentNodeName(currentTasks.get(0).getName());
    } else {
      workflow.setCurrentNodeKey("");
      workflow.setCurrentNodeName("");
      workflow.setApproverName("");
      workflow.setApproverBy("");
      workflow.setApproverId("");
    }
  }

  /**
   * 流程跳转
   *
   * @param processInstanceId 流程实例ID
   * @param fromActivityId 跳转起始节点
   * @param toActivityId 跳转目的节点
   */
  private void jump(String processInstanceId, String fromActivityId, String toActivityId) {
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    ManagementService managementService = engine.getManagementService();
    // 判断是否同一个节点
    Assert.notEquals(fromActivityId, toActivityId, "不能跳到相同节点");
    // 实例化自定义跳转Command类
    DynamicJumpCmd dynamicJumpCmd = new DynamicJumpCmd(processInstanceId, fromActivityId, toActivityId);
    // 通过ManagementService管理服务执行自定义跳转Command类
    managementService.executeCommand(dynamicJumpCmd);
  }
}

