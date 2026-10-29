package com.twinkle.todoremind;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.service.IWorkflowService;
import com.twinkle.system.service.ISysConfigService;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import com.twinkle.todoremind.domain.TodoRemindItem;
import com.twinkle.todoremind.domain.TodoRemindRule;
import com.twinkle.todoremind.domain.TodoRemindSendLog;
import com.twinkle.todoremind.notifier.LogTodoRemindNotifier;
import com.twinkle.todoremind.notifier.NoOpTodoRemindNotifier;
import com.twinkle.todoremind.notifier.TodoRemindNotifierRegistry;
import com.twinkle.todoremind.notifier.TodoRemindNotifyCommand;
import com.twinkle.todoremind.notifier.TodoRemindNotifyResult;
import com.twinkle.todoremind.notifier.InAppTodoRemindNotifier;
import com.twinkle.todoremind.notifier.TodoRemindNotifier;
import com.twinkle.todoremind.service.TodoRemindItemService;
import com.twinkle.todoremind.service.TodoRemindRuleService;
import com.twinkle.todoremind.service.TodoRemindSendLogService;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** Switch short-circuit, sync/pending/record, and stub notifier; no Spring. */
class TodoRemindAppServiceTest {
  private ISysConfigService configs;
  private TodoRemindRuleService rules;
  private TodoRemindItemService items;
  private TodoRemindSendLogService sendLogs;
  private TodoRemindNotifierRegistry notifiers;
  private IWorkflowService workflows;
  private TodoRemindAppService app;
  private TodoRemindNotifier stubNotifier;

  @BeforeEach
  void setUp() {
    configs = mock(ISysConfigService.class);
    rules = mock(TodoRemindRuleService.class);
    items = mock(TodoRemindItemService.class);
    sendLogs = mock(TodoRemindSendLogService.class);
    workflows = mock(IWorkflowService.class);
    stubNotifier = mock(TodoRemindNotifier.class);
    when(stubNotifier.channel()).thenReturn("log");
    when(stubNotifier.notify(any())).thenReturn(TodoRemindNotifyResult.ok("logged"));
    notifiers = new TodoRemindNotifierRegistry(List.of(stubNotifier, new NoOpTodoRemindNotifier(), new InAppTodoRemindNotifier()));
    app = new TodoRemindAppService(configs, rules, items, sendLogs, notifiers, workflows);
  }

  @Test
  void disabledSyncHasZeroSideEffects() {
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_ENABLED)).thenReturn("false");
    assertEquals(0, app.syncAfterWorkflow("biz_application", 9L));
    assertEquals(0, app.sync());
    verifyNoInteractions(rules, items, workflows, sendLogs);
  }

  @Test
  void disabledSelectPendingIsEmpty() {
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_ENABLED)).thenReturn(null);
    assertTrue(app.selectPending(10).isEmpty());
    verify(items, never()).selectPending(any(), anyInt());
  }

  @Test
  void disabledSendPendingBatchIsZero() {
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_ENABLED)).thenReturn("0");
    assertEquals(0, app.sendPendingBatch());
    verify(items, never()).selectPending(any(), anyInt());
    verifyNoInteractions(sendLogs);
  }

  @Test
  void enabledSelectPendingDelegates() {
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_ENABLED)).thenReturn("true");
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_BATCH_LIMIT)).thenReturn("50");
    TodoRemindItem row = pendingItem(1L);
    when(items.selectPending(any(Date.class), eq(20))).thenReturn(List.of(row));
    assertEquals(List.of(row), app.selectPending(20));
  }

  @Test
  void enabledRecordSendResultWritesLogAndAdvancesItem() {
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_ENABLED)).thenReturn("true");
    TodoRemindItem row = pendingItem(3L);
    row.setRuleId(11L);
    row.setSendCount(2);
    when(items.getById(3L)).thenReturn(row);
    TodoRemindRule rule = new TodoRemindRule();
    rule.setId(11L);
    rule.setIntervalMinutes(30);
    when(rules.getById(11L)).thenReturn(rule);

    app.recordSendResult(3L, true, "log", "logged");

    verify(items)
        .updateAfterSend(eq(3L), eq("pending"), isNull(), any(Date.class), any(Date.class), eq(3));
    ArgumentCaptor<TodoRemindSendLog> cap = ArgumentCaptor.forClass(TodoRemindSendLog.class);
    verify(sendLogs).append(cap.capture());
    assertEquals(3L, cap.getValue().getItemId());
    assertEquals("log", cap.getValue().getChannel());
    assertTrue(cap.getValue().getSuccess());
    assertEquals("logged", cap.getValue().getMessage());
  }

  @Test
  void enabledSendPendingBatchNotifiesAndRecords() {
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_ENABLED)).thenReturn("true");
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_CHANNEL)).thenReturn("log");
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_BATCH_LIMIT)).thenReturn("10");
    TodoRemindItem row = pendingItem(5L);
    row.setRuleId(1L);
    when(items.selectPending(any(Date.class), eq(10))).thenReturn(List.of(row));
    when(items.getById(5L)).thenReturn(row);
    TodoRemindRule rule = new TodoRemindRule();
    rule.setId(1L);
    rule.setIntervalMinutes(60);
    when(rules.getById(1L)).thenReturn(rule);

    assertEquals(1, app.sendPendingBatch());
    verify(stubNotifier).notify(any(TodoRemindNotifyCommand.class));
    verify(sendLogs).append(any(TodoRemindSendLog.class));
  }

  @Test
  void enabledSyncClosesWhenWorkflowMissing() {
    when(configs.selectConfigByKey(TodoRemindAppService.CONFIG_ENABLED)).thenReturn("true");
    TodoRemindRule rule = new TodoRemindRule();
    rule.setId(1L);
    rule.setBizModel("biz_application");
    rule.setEnabled(true);
    when(rules.findEnabledByModel("biz_application")).thenReturn(rule);
    when(workflows.getOne("biz_application", 9L)).thenReturn(null);
    assertEquals(0, app.syncAfterWorkflow("biz_application", 9L));
    verify(items).closeOpen("biz_application", 9L);
  }

  @Test
  void notifierRegistryRejectsUnknownChannel() {
    TodoRemindNotifierRegistry registry =
        new TodoRemindNotifierRegistry(List.of(new LogTodoRemindNotifier(), new NoOpTodoRemindNotifier()));
    assertThrows(RuntimeException.class, () -> registry.require("dingtalk"));
    assertEquals("log", registry.require("log").channel());
    assertEquals("noop", registry.require("noop").channel());
  }

  @Test
  void stubNotifiersHaveNoVendorSideEffects() {
    assertEquals("noop", new NoOpTodoRemindNotifier().notify(cmd()).message());
    assertEquals("inapp-stub", new InAppTodoRemindNotifier().notify(cmd()).message());
    assertTrue(new LogTodoRemindNotifier().notify(cmd()).success());
  }

  private static TodoRemindItem pendingItem(Long id) {
    TodoRemindItem row = new TodoRemindItem();
    row.setId(id);
    row.setBizModel("biz_application");
    row.setBizId(9L);
    row.setTaskKind("approve");
    row.setAssignee("alice");
    row.setTitle("biz_application#9:approve");
    row.setStatus("pending");
    row.setSendCount(0);
    return row;
  }

  private static TodoRemindNotifyCommand cmd() {
    return new TodoRemindNotifyCommand(1L, "biz_application", 9L, "approve", "alice", "t");
  }
}
