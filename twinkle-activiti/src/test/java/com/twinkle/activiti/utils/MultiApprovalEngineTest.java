package com.twinkle.activiti.utils;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.activiti.service.DynamicJumpCmd;
import com.twinkle.activiti.service.MultiApprovalService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.ProcessEngineConfiguration;
import org.activiti.engine.task.Task;
import org.junit.jupiter.api.*;

/** Real fixed Activiti engine, isolated H2; no Spring or external database. */
class MultiApprovalEngineTest {
  static ProcessEngine engine;
  static MultiApprovalService multi;

  /** Create the isolated engine and real parallel multi-instance definition. */
  @BeforeAll
  static void setup() {
    engine =
        ProcessEngineConfiguration.createStandaloneInMemProcessEngineConfiguration()
            .setJdbcUrl("jdbc:h2:mem:multi_approval;DB_CLOSE_DELAY=-1")
            .setDatabaseSchemaUpdate("true")
            .setAsyncExecutorActivate(false)
            .setHistory("full")
            .buildProcessEngine();
    multi =
        new MultiApprovalService(
            engine.getRuntimeService(),
            engine.getTaskService(),
            engine.getRepositoryService(),
            engine.getHistoryService());
    engine
        .getRepositoryService()
        .createDeployment()
        .addClasspathResource("processes/twinkle-application-multi.bpmn20.xml")
        .deploy();
  }

  /** Close connections and engine executors. */
  @AfterAll
  static void close() {
    if (engine != null) engine.close();
  }

  /**
   * @param mode review mode @param skip whether to skip review @return started instance
   */
  static String start(String mode, boolean skip) {
    Map<String, Object> variables = new HashMap<>();
    variables.put("applicant", "starter");
    variables.put("reviewers", List.of("alice", "bob", "carol"));
    variables.put("approvers", List.of("david", "erin"));
    variables.put("task_review_mode", mode);
    variables.put("task_approval_mode", "all");
    variables.put("skipReview", skip);
    variables.put("_ACTIVITI_SKIP_EXPRESSION_ENABLED", true);
    multi.validateBindings("twinkleApplicationMulti", variables);
    String id =
        engine
            .getRuntimeService()
            .startProcessInstanceByKey("twinkleApplicationMulti", variables)
            .getId();
    engine.getTaskService().complete(tasks(id).get(0).getId());
    multi.snapshot(id);
    return id;
  }

  /**
   * @param id process @return active tasks
   */
  static List<Task> tasks(String id) {
    return engine.getTaskService().createTaskQuery().processInstanceId(id).active().list();
  }

  /**
   * @param task task to pass
   */
  static void pass(Task task) {
    multi.decide(task, true);
    engine.getTaskService().complete(task.getId());
    multi.snapshot(task.getProcessInstanceId());
  }

  /** Every participant must pass; only the last vote advances. */
  @Test
  void allRequiresEveryVote() {
    String id = start("all", false);
    assertEquals(3, tasks(id).size());
    Object reviewRound =
        engine
            .getTaskService()
            .getVariableLocal(tasks(id).get(0).getId(), MultiApprovalService.ROUND);
    assertFalse(multi.willAdvance(tasks(id).get(0)));
    pass(tasks(id).get(0));
    assertEquals(2, tasks(id).size());
    pass(tasks(id).get(0));
    assertEquals(1, tasks(id).size());
    assertTrue(multi.willAdvance(tasks(id).get(0)));
    pass(tasks(id).get(0));
    assertEquals(2, tasks(id).size());
    assertTrue(tasks(id).stream().allMatch(t -> t.getTaskDefinitionKey().equals("task_approval")));
    assertNotEquals(
        reviewRound,
        engine
            .getTaskService()
            .getVariableLocal(tasks(id).get(0).getId(), MultiApprovalService.ROUND));
  }

  /** Any one passing vote cancels peers with preserved non-approval decisions. */
  @Test
  void anyCancelsRemainingTasks() {
    String id = start("any", false);
    var before = tasks(id);
    pass(before.get(0));
    assertTrue(tasks(id).stream().allMatch(t -> t.getTaskDefinitionKey().equals("task_approval")));
    for (Task peer : before.subList(1, before.size())) {
      var history =
          engine
              .getHistoryService()
              .createHistoricTaskInstanceQuery()
              .taskId(peer.getId())
              .includeTaskLocalVariables()
              .singleResult();
      assertNotNull(history.getEndTime());
      assertEquals("cancelled", history.getTaskLocalVariables().get(MultiApprovalService.DECISION));
    }
  }

  /**
   * Rejection removes the entire MI scope and reentry opens a new full round without inheriting
   * votes.
   */
  @Test
  void rejectionAndReentryAreWholeNewRound() {
    String id = start("all", false);
    Object oldRound =
        engine
            .getTaskService()
            .getVariableLocal(tasks(id).get(0).getId(), MultiApprovalService.ROUND);
    pass(tasks(id).get(0));
    Task reject = tasks(id).get(0);
    multi.decide(reject, false);
    engine
        .getManagementService()
        .executeCommand(new DynamicJumpCmd(id, "task_review", "task_applicant_node"));
    assertEquals(1, tasks(id).size());
    assertEquals("task_applicant_node", tasks(id).get(0).getTaskDefinitionKey());
    engine.getTaskService().complete(tasks(id).get(0).getId());
    multi.snapshot(id);
    assertEquals(3, tasks(id).size());
    assertNotEquals(
        oldRound,
        engine
            .getTaskService()
            .getVariableLocal(tasks(id).get(0).getId(), MultiApprovalService.ROUND));
    assertTrue(
        tasks(id).stream()
            .allMatch(
                t ->
                    engine
                            .getTaskService()
                            .getVariableLocal(t.getId(), MultiApprovalService.DECISION)
                        == null));
  }

  /** Static model configuration must not silently override the form's all-vote business rule. */
  @Test
  void contradictoryBlueprintIsRejectedBeforeStart() throws Exception {
    String xml;
    try (var input =
        MultiApprovalEngineTest.class
            .getClassLoader()
            .getResourceAsStream("processes/twinkle-application-multi.bpmn20.xml")) {
      xml = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
    }
    xml =
        xml.replace("twinkleApplicationMulti", "staticMultiProbe")
            .replace(
                "${task_review_mode == 'any' || nrOfCompletedInstances == nrOfInstances}",
                "${nrOfCompletedInstances >= 1}");
    engine
        .getRepositoryService()
        .createDeployment()
        .addString("static-multi-probe.bpmn20.xml", xml)
        .deploy();
    assertThrows(
        com.twinkle.common.exception.ServiceException.class,
        () ->
            multi.validateBindings(
                "staticMultiProbe",
                Map.of(
                    "task_review_mode",
                    "all",
                    "reviewers",
                    List.of("alice", "bob"),
                    "task_approval_mode",
                    "single",
                    "approvers",
                    List.of("carol"))));
  }

  /** Skip remains engine-driven and does not create usable review tasks. */
  @Test
  void expressionSkipBypassesWholePanel() {
    String id = start("all", true);
    assertEquals(2, tasks(id).size());
    assertTrue(tasks(id).stream().allMatch(t -> t.getTaskDefinitionKey().equals("task_approval")));
  }
}
