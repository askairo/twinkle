package com.twinkle.activiti.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.service.DynamicJumpCmd;
import java.util.Map;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.ProcessEngineConfiguration;
import org.activiti.engine.task.Task;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** 使用隔离 H2 验证真实 Activiti 表达式和跳转，不连接外部服务。 */
class TwinkleWorkflowEngineTest {
  private static ProcessEngine engine;

  /** 创建隔离流程引擎并部署带 DI 的通用申请。 */
  @BeforeAll
  static void setup() {
    engine =
        ProcessEngineConfiguration.createStandaloneInMemProcessEngineConfiguration()
            .setJdbcUrl("jdbc:h2:mem:twinkle_workflow_test;DB_CLOSE_DELAY=-1")
            .setDatabaseSchemaUpdate(ProcessEngineConfiguration.DB_SCHEMA_UPDATE_TRUE)
            .setAsyncExecutorActivate(false)
            .setHistory("full")
            .buildProcessEngine();
    engine
        .getRepositoryService()
        .createDeployment()
        .addClasspathResource("processes/twinkle-application.bpmn20.xml")
        .deploy();
  }

  /** 释放测试数据库连接和线程。 */
  @AfterAll
  static void close() {
    if (engine != null) engine.close();
  }

  /** 表达式为真时完成发起人任务后直接进入审批节点。 */
  @Test
  void skipsReviewWhenExpressionIsTrue() {
    String instance = start(true);
    engine.getTaskService().complete(current(instance).getId());
    assertEquals("task_approval", current(instance).getTaskDefinitionKey());
  }

  /** 表达式为假时保留初审节点，支持向上一步及更早历史节点跳转。 */
  @Test
  void returnsToPreviousOrSpecifiedHistoricalNode() {
    String instance = start(false);
    engine.getTaskService().complete(current(instance).getId());
    assertEquals("task_review", current(instance).getTaskDefinitionKey());
    engine.getTaskService().complete(current(instance).getId());
    assertEquals("task_approval", current(instance).getTaskDefinitionKey());
    engine
        .getManagementService()
        .executeCommand(new DynamicJumpCmd(instance, "task_approval", "task_review"));
    assertEquals("task_review", current(instance).getTaskDefinitionKey());
    engine.getTaskService().complete(current(instance).getId());
    engine
        .getManagementService()
        .executeCommand(
            new DynamicJumpCmd(instance, "task_approval", ProcessConstants.TASK_APPLY_NODE));
    assertEquals(ProcessConstants.TASK_APPLY_NODE, current(instance).getTaskDefinitionKey());
    assertFalse(
        engine
            .getHistoryService()
            .createHistoricTaskInstanceQuery()
            .processInstanceId(instance)
            .finished()
            .list()
            .isEmpty());
    assertNotNull(
        engine
            .getRepositoryService()
            .getBpmnModel(current(instance).getProcessDefinitionId())
            .getLocationMap()
            .get("task_review"));
  }

  /**
   * 发起独立流程实例。
   *
   * @param skip 是否跳过初审
   * @return 实例标识
   */
  private static String start(boolean skip) {
    return engine
        .getRuntimeService()
        .startProcessInstanceByKey(
            "twinkleApplication",
            Map.of(
                "applicant",
                "starter",
                "reviewer",
                "reviewer",
                "approver",
                "approver",
                "skipReview",
                skip,
                ProcessConstants._ACTIVITI_SKIP_EXPRESSION_ENABLED,
                true))
        .getId();
  }

  /**
   * 获取测试实例唯一活动任务。
   *
   * @param instance 流程实例
   * @return 当前活动任务
   */
  private static Task current(String instance) {
    return engine.getTaskService().createTaskQuery().processInstanceId(instance).singleResult();
  }
}
