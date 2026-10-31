package com.twinkle.activiti.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.common.enums.WorkflowStatus;
import com.twinkle.common.utils.StringUtils;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.activiti.bpmn.model.*;
import org.activiti.bpmn.model.Process;
import org.activiti.engine.*;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;

@Slf4j
public class ProcessHelper {
  /**
   * 获取当前任务
   *
   * @param processInstanceId 流程实例ID
   * @return 任务
   */
  public static Task getCurrentTaskByProcessInstanceId(String processInstanceId) {
    // 返回当前任务
    List<Task> tasks = getCurrentTasksByProcessInstanceId(processInstanceId);
    if (!tasks.isEmpty()) {
      return tasks.get(0);
    }
    return null;
  }

  public static List<Task> getCurrentTasksByProcessInstanceId(String processInstanceId) {
    return ProcessHelper.getTaskService()
        .createTaskQuery()
        .processInstanceId(processInstanceId)
        .active()
        .list();
  }

  /**
   * 根据流程实例ID获取对应流程定义的用户任务节点集合
   *
   * @param processInstanceId 流程实例ID
   * @return 用户任务节点集合
   */
  public static List<UserTask> getUserTasksByProcessInstanceId(String processInstanceId) {
    // 获取流程引擎
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    // 获取RepositoryService
    RepositoryService repositoryService = engine.getRepositoryService();
    HistoricProcessInstance processInstance =
        ProcessHelper.getHistoryService()
            .createHistoricProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
    // 获取BpmnModel
    BpmnModel bpmnModel = repositoryService.getBpmnModel(processInstance.getProcessDefinitionId());
    // 获取流程
    Process process = bpmnModel.getProcesses().get(0);
    List<UserTask> userTasks = new ArrayList<UserTask>();
    // 遍历流程中的节点
    for (FlowElement flowElement : process.getFlowElements()) {
      if (flowElement instanceof UserTask userTask) {
        userTasks.add(userTask);
      }
    }
    // 如果formKey（约定填SN序号）不为空，则根据formKey排序
    if (CollectionUtil.isNotEmpty(userTasks)) {
      String firstFormKey = userTasks.get(0).getFormKey();
      if (StrUtil.isNotBlank(firstFormKey)) {
        userTasks.sort(Comparator.comparing(UserTask::getFormKey));
      }
    }
    return userTasks;
  }

  public static List<UserTask> getUserTasksByProcessInstanceIdAfterTaskSn(
      String processInstanceId, Integer taskSn) {
    // 获取流程引擎
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    // 获取RepositoryService
    RepositoryService repositoryService = engine.getRepositoryService();
    HistoricProcessInstance processInstance =
        ProcessHelper.getHistoryService()
            .createHistoricProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
    // 获取BpmnModel
    BpmnModel bpmnModel = repositoryService.getBpmnModel(processInstance.getProcessDefinitionId());
    // 获取流程
    Process process = bpmnModel.getProcesses().get(0);
    List<UserTask> userTasks = new ArrayList<UserTask>();
    // 遍历流程中的节点
    for (FlowElement flowElement : process.getFlowElements()) {
      if (flowElement instanceof UserTask userTask) {
        int tempSn =
            ProcessHelper.getTaskSn(userTask.getExtensionElements(), userTask.getFormKey());
        if (tempSn >= taskSn) {
          userTasks.add(userTask);
        }
      }
    }
    return userTasks;
  }

  public static String getExtensionElementsProperty(
      String processDefinitionId, String taskDefinitionKey, String propertyName) {
    // 获取流程引擎
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    // 获取RepositoryService
    RepositoryService repositoryService = engine.getRepositoryService();
    // 获取BpmnModel
    BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinitionId);
    // 获取流程
    Process process = bpmnModel.getProcesses().get(0);
    // 遍历流程中的节点
    for (FlowElement flowElement : process.getFlowElements()) {
      if (flowElement instanceof UserTask && taskDefinitionKey.equals(flowElement.getId())) {
        Map<String, List<ExtensionElement>> elementsMap = flowElement.getExtensionElements();
        for (List<ExtensionElement> elements : elementsMap.values()) {
          return getExtensionElementsProperty(elements, propertyName);
        }
      }
    }
    return "";
  }

  public static String getExtensionElementsProperty(
      Map<String, List<ExtensionElement>> taskElements, String propertyName) {
    for (List<ExtensionElement> elements : taskElements.values()) {
      return getExtensionElementsProperty(elements, propertyName);
    }
    return "";
  }

  private static String getExtensionElementsProperty(
      List<ExtensionElement> elements, String propertyName) {
    ExtensionElement element = elements.get(0);
    Map<String, List<ExtensionElement>> childElements = element.getChildElements();
    for (List<ExtensionElement> f1ElementList : childElements.values()) {
      Map<String, List<ExtensionAttribute>> attributes = f1ElementList.get(0).getAttributes();
      if (attributes.isEmpty()) {
        getExtensionElementsProperty(elements, propertyName);
      } else {
        /*这数据结构比较怪异：<activiti:property name="sn" value="1" />
        name,value存在map({"name",{name:"name",value:"sn"}},{"value",{name:"value",value:"3"}})里*/
        for (String k : attributes.keySet()) {
          ExtensionAttribute attributeName = attributes.get(k).get(0);
          if (propertyName.equals(attributeName.getValue())) {
            ExtensionAttribute attributeValue = attributes.get("value").get(0);
            return attributeValue.getValue();
          }
        }
      }
    }
    return "";
  }

  public static int getTaskSn(Map<String, List<ExtensionElement>> taskElements, String formKey) {
    String sn = getExtensionElementsProperty(taskElements, ProcessConstants.TASK_SN_PROPERTY_NAME);
    if (StringUtils.isBlank(sn)) sn = formKey;
    try {
      return Integer.parseInt(sn);
    } catch (Exception e) {
      log.error("sn转换Integer报错: SN:{},错误:{}", sn, e.getMessage());
    }
    return 0;
  }

  public static int getTaskSn(
      String processDefinitionId, String taskDefinitionKey, String formKey) {
    String sn =
        getExtensionElementsProperty(
            processDefinitionId, taskDefinitionKey, ProcessConstants.TASK_SN_PROPERTY_NAME);
    if (StringUtils.isBlank(sn)) sn = formKey;
    try {
      return Integer.parseInt(sn);
    } catch (Exception e) {
      log.error("sn转换Integer报错: SN:{},错误:{}", sn, e.getMessage());
    }
    return 0;
  }

  public static Task findCurrentTask(String processInstanceId, String assignee) {
    List<Task> tasks =
        ProcessHelper.getTaskService()
            .createTaskQuery()
            .processInstanceId(processInstanceId)
            .taskAssignee(assignee)
            .list();
    Assert.notEmpty(tasks, "您不是当前的审批人，无权限审批。");
    Task currentTask = tasks.get(0);
    Assert.notNull(currentTask.getAssignee(), "当前流程审批人为空，请跟管理员确认流程是否正确。");
    Assert.isTrue(currentTask.getAssignee().equals(assignee), "您不是当前的审批人，无权限审批。");
    return currentTask;
  }

  /**
   * 查找上一个任务节点，按照流程配置序号sn
   *
   * @param processInstanceId 流程实例ID
   * @return 历史任务
   */
  public static String findPreTask(String processInstanceId) {
    // 检查 processInstanceId 是否为空
    if (StrUtil.isBlank(processInstanceId)) {
      return null;
    }
    // 获取当前任务，注意对null的处理
    List<Task> tasks =
        ProcessHelper.getTaskService()
            .createTaskQuery()
            .processInstanceId(processInstanceId)
            .list();
    Task currentTask = tasks.get(0);
    if (currentTask == null) {
      return null; // 如果没有当前任务，则认为无法找到历史任务
    }

    // 直接在查询时过滤掉 deleteReason 不为空的(不为空即为非驳回) 并且创建时间早于当前task
    List<HistoricTaskInstance> historyTaskList =
        ProcessHelper.getHistoryService()
            .createHistoricTaskInstanceQuery()
            .processInstanceId(processInstanceId)
            .taskDeleteReason(null) // 过滤掉 deleteReason 不为空的记录
            .taskCreatedBefore(currentTask.getCreateTime())
            .finished()
            .list();

    // 如果历史任务列表为空，直接返回null
    if (historyTaskList.isEmpty()) {
      return null;
    }

    // 对历史任务按结束时间进行倒序排序
    historyTaskList.sort(Comparator.comparing(HistoricTaskInstance::getEndTime).reversed());
    int currentSn =
        ProcessHelper.getTaskSn(
            currentTask.getProcessDefinitionId(),
            currentTask.getTaskDefinitionKey(),
            currentTask.getFormKey());

    return historyTaskList.stream()
        .filter(item -> item.getAssignee() != null)
        .map(
            item ->
                new AbstractMap.SimpleEntry<>(
                    item,
                    getTaskSn(
                        item.getProcessDefinitionId(),
                        item.getTaskDefinitionKey(),
                        item.getFormKey())))
        .filter(entry -> entry.getValue() < currentSn)
        .map(entry -> entry.getKey().getTaskDefinitionKey())
        .findFirst()
        .orElse(null);
  }

  /**
   * 获取流程变量（排除掉用户任务的变量）
   *
   * @param processInstanceId 流程实例ID
   * @return 流程变量
   */
  public static Map<String, HistoricVariableInstance> getProcessVariables(
      String processInstanceId) {
    HistoricProcessInstance historicProcessInstance =
        ProcessHelper.getHistoryService()
            .createHistoricProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
    Map<String, HistoricVariableInstance> variables = new HashMap<>();
    if (historicProcessInstance != null) {
      List<HistoricVariableInstance> historicVariables =
          ProcessHelper.getHistoryService()
              .createHistoricVariableInstanceQuery()
              .processInstanceId(processInstanceId)
              .excludeTaskVariables()
              .list();
      for (HistoricVariableInstance variable : historicVariables) {
        variables.put(variable.getVariableName(), variable);
      }
    } else {
      log.error("No historic process instance found with id: {}", processInstanceId);
    }
    return variables;
  }

  /**
   * 获取流程变量（排除掉用户任务的变量）
   *
   * @param processInstanceId 流程实例ID
   * @return 流程变量
   */
  public static Map<String, Object> getProcessRuVariables(String processInstanceId) {
    ProcessInstance processInstance =
        ProcessHelper.getRuntimeService()
            .createProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
    return processInstance.getProcessVariables();
  }

  public static boolean isProcessInstanceEnded(String processInstanceId) {
    // 根据流程实例 ID 查询流程实例
    ProcessInstance processInstance =
        ProcessEngines.getDefaultProcessEngine()
            .getRuntimeService()
            .createProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
    // 判断流程实例是否结束
    return processInstance == null || processInstance.isEnded();
  }

  /**
   * 根据代办节点和上一节点状态判定当前流程状态 用于审批（通过或者驳回）的场景，不适用于发起 如果当前节点是发起人节点，流程状态设定为待重申
   * 如果当前节点不是发起人节点，但是上一个节点状态为待重申（待重申只会有审批通过不会有驳回），流程状态设定为待审批 其他的默认为审批中
   *
   * @param currentNodeKey 当前节点key
   * @param beforeWorkflowStatus 上一节点状态（修改前状态）
   */
  public static Integer getWorkflowStatus(String currentNodeKey, Integer beforeWorkflowStatus) {
    if (StrUtil.equals(currentNodeKey, ProcessConstants.TASK_APPLY_NODE)) {
      return WorkflowStatus.TO_BE_REITERATED.getCode();
    } else if (beforeWorkflowStatus == WorkflowStatus.TO_BE_REITERATED.getCode()) {
      return WorkflowStatus.PENDING_APPROVAL.getCode();
    }
    return WorkflowStatus.IN_APPROVAL.getCode();
  }

  public static TaskService getTaskService() {
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    return engine.getTaskService();
  }

  public static HistoryService getHistoryService() {
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    return engine.getHistoryService();
  }

  public static RuntimeService getRuntimeService() {
    ProcessEngine engine = ProcessEngines.getDefaultProcessEngine();
    return engine.getRuntimeService();
  }

  public static String getAssigneeValue(String assigneeExpression) {
    return assigneeExpression.replace("$", "").replace("{", "").replace("}", "");
  }

  public static Map<String, List<String>> convertHistoricVariableInstances(
      Map<String, HistoricVariableInstance> variables) {
    return variables.entrySet().stream()
        .filter(entry -> entry.getValue().getValue() != null)
        .collect(
            Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                  String value = entry.getValue().getValue().toString();
                  String type = entry.getValue().getVariableTypeName();
                  try {
                    if ("json".equals(type)) {
                      return JSONUtil.parseArray(value).toList(String.class);
                    } else {
                      if (value.contains(",")) {
                        return Arrays.asList(value.split(","));
                      } else {
                        return Collections.singletonList(value);
                      }
                    }
                  } catch (Exception e) {
                    log.error("解析流程变量报错，value：{}", value, e);
                    return Collections.emptyList();
                  }
                }));
  }

  public static List<String> convertVariableInstance(VariableInstance variable) {
    String value = variable.getTextValue();
    String type = variable.getTypeName();
    try {
      if ("json".equals(type)) {
        return JSONUtil.parseArray(value).toList(String.class);
      } else {
        return Collections.singletonList(value);
      }
    } catch (Exception e) {
      log.error("解析流程变量报错，value：{}", value, e);
      return Collections.emptyList();
    }
  }
}
