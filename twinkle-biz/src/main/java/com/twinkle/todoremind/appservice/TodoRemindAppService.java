package com.twinkle.todoremind.appservice;

import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.service.IWorkflowService;
import com.twinkle.activiti.utils.ProcessHelper;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.service.ISysConfigService;
import com.twinkle.todoremind.domain.TodoRemindItem;
import com.twinkle.todoremind.domain.TodoRemindRule;
import com.twinkle.todoremind.domain.TodoRemindSendLog;
import com.twinkle.todoremind.notifier.TodoRemindNotifier;
import com.twinkle.todoremind.notifier.TodoRemindNotifierRegistry;
import com.twinkle.todoremind.notifier.TodoRemindNotifyCommand;
import com.twinkle.todoremind.notifier.TodoRemindNotifyResult;
import com.twinkle.todoremind.service.TodoRemindItemService;
import com.twinkle.todoremind.service.TodoRemindRuleService;
import com.twinkle.todoremind.service.TodoRemindSendLogService;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * TodoRemind orchestration: sync / selectPending / recordSendResult / send batch. Complementary to
 * WorkItemFact; does not change /workbench/todos contract. When {@code todo.remind.enabled} is
 * false (default), mutating entry points short-circuit with zero side effects.
 *
 * <p>Failure policy: notifier ordinary failures return {@code fail()} and are recorded; unexpected
 * RuntimeException per item is caught, recorded as failed send_log, and the batch continues. No
 * silent swallow.
 */
@Service
@RequiredArgsConstructor
public class TodoRemindAppService {
  public static final String CONFIG_ENABLED = "todo.remind.enabled";
  public static final String CONFIG_CHANNEL = "todo.remind.channel";
  public static final String CONFIG_BATCH_LIMIT = "todo.remind.batch-limit";

  private static final Logger log = LoggerFactory.getLogger(TodoRemindAppService.class);
  private static final String TASK_APPLICANT = "task_applicant_node";

  private final ISysConfigService configs;
  private final TodoRemindRuleService rules;
  private final TodoRemindItemService items;
  private final TodoRemindSendLogService sendLogs;
  private final TodoRemindNotifierRegistry notifiers;
  private final IWorkflowService workflows;

  /**
   * @return whether global switch is on; blank/missing treated as off
   */
  @Transactional(readOnly = true)
  public boolean isEnabled() {
    String raw = configs.selectConfigByKey(CONFIG_ENABLED);
    return raw != null
        && ("true".equalsIgnoreCase(raw.trim())
            || "1".equals(raw.trim())
            || "Y".equalsIgnoreCase(raw.trim()));
  }

  /**
   * Sync reminder items for one business document after workflow transition. No-op when disabled.
   * Closes open items when process ended or missing.
   *
   * @param bizModel registered model
   * @param bizId business id
   * @return number of upserted pending rows, or 0 when disabled
   */
  @Transactional(rollbackFor = Exception.class)
  public int syncAfterWorkflow(String bizModel, Long bizId) {
    if (!isEnabled()) {
      return 0;
    }
    if (bizModel == null || bizModel.isBlank() || bizId == null) {
      throw new ServiceException("待办提醒同步需要业务模型与单据 ID。");
    }
    TodoRemindRule rule = rules.findEnabledByModel(bizModel);
    if (rule == null) {
      log.debug("[todo-remind] no enabled rule for model={}", bizModel);
      return 0;
    }
    Workflow workflow = workflows.getOne(bizModel, bizId);
    if (workflow == null
        || workflow.getProcInstId() == null
        || workflow.getProcInstId().isBlank()
        || ProcessHelper.isProcessInstanceEnded(workflow.getProcInstId())) {
      items.closeOpen(bizModel, bizId);
      return 0;
    }
    List<Task> active =
        ProcessHelper.getTaskService()
            .createTaskQuery()
            .processInstanceId(workflow.getProcInstId())
            .active()
            .list();
    Set<String> keep = new HashSet<>();
    int upserted = 0;
    Date now = new Date();
    for (Task task : active) {
      if (task.getAssignee() == null || task.getAssignee().isBlank()) {
        continue;
      }
      String taskKind = TASK_APPLICANT.equals(task.getTaskDefinitionKey()) ? "resubmit" : "approve";
      keep.add(naturalKey(bizModel, bizId, taskKind, task.getAssignee()));
      TodoRemindItem existing = items.findNatural(bizModel, bizId, taskKind, task.getAssignee());
      if (existing == null) {
        TodoRemindItem created = new TodoRemindItem();
        created.setRuleId(rule.getId());
        created.setBizModel(bizModel);
        created.setBizId(bizId);
        created.setTaskKind(taskKind);
        created.setAssignee(task.getAssignee());
        created.setTitle(buildTitle(bizModel, bizId, taskKind));
        created.setStatus("pending");
        created.setNextSendTime(now);
        created.setSendCount(0);
        created.setCreateBy("todo-remind");
        created.setCreateTime(now);
        items.saveItem(created);
        upserted++;
      } else if (!"pending".equals(existing.getStatus())) {
        existing.setStatus("pending");
        existing.setTitle(buildTitle(bizModel, bizId, taskKind));
        existing.setRuleId(rule.getId());
        existing.setNextSendTime(now);
        existing.setLastError(null);
        existing.setUpdateBy("todo-remind");
        existing.setUpdateTime(now);
        items.saveItem(existing);
        upserted++;
      }
    }
    for (TodoRemindItem open : items.listOpen(bizModel, bizId)) {
      if (!keep.contains(
          naturalKey(
              open.getBizModel(), open.getBizId(), open.getTaskKind(), open.getAssignee()))) {
        open.setStatus("closed");
        open.setUpdateBy("todo-remind");
        open.setUpdateTime(now);
        items.saveItem(open);
      }
    }
    return upserted;
  }

  /**
   * Re-sync distinct open reminder documents (and no-op when disabled). Primary population path
   * remains workflow hooks via {@link #syncAfterWorkflow}.
   *
   * @return total upserted count
   */
  @Transactional(rollbackFor = Exception.class)
  public int sync() {
    if (!isEnabled()) {
      return 0;
    }
    Set<String> seen = new LinkedHashSet<>();
    int total = 0;
    for (TodoRemindItem open : items.listNonClosed()) {
      String key = open.getBizModel() + "|" + open.getBizId();
      if (!seen.add(key)) {
        continue;
      }
      total += syncAfterWorkflow(open.getBizModel(), open.getBizId());
    }
    return total;
  }

  /**
   * @param limit max rows; uses config default when &lt;=0
   * @return pending due items, empty when disabled
   */
  @Transactional(readOnly = true)
  public List<TodoRemindItem> selectPending(int limit) {
    if (!isEnabled()) {
      return List.of();
    }
    int capped = limit > 0 ? limit : resolveBatchLimit();
    return items.selectPending(new Date(), capped);
  }

  /**
   * Persist one send outcome and advance item schedule. Allowed even if the switch flips mid-flight
   * so results are not lost.
   *
   * @param itemId item @param success notifier outcome @param channel channel used @param message
   *     detail
   */
  @Transactional(rollbackFor = Exception.class)
  public void recordSendResult(Long itemId, boolean success, String channel, String message) {
    if (itemId == null) {
      throw new ServiceException("记录发送结果需要条目 ID。");
    }
    TodoRemindItem item = items.getById(itemId);
    if (item == null) {
      throw new ServiceException("提醒条目不存在：" + itemId);
    }
    TodoRemindRule rule = rules.getById(item.getRuleId());
    int interval =
        rule != null && rule.getIntervalMinutes() != null
            ? Math.max(1, rule.getIntervalMinutes())
            : 60;
    Date now = new Date();
    Calendar cal = Calendar.getInstance();
    cal.setTime(now);
    cal.add(Calendar.MINUTE, interval);
    Date next = cal.getTime();
    int sendCount = (item.getSendCount() == null ? 0 : item.getSendCount()) + 1;
    // Success keeps recurring pending on interval; failure marks failed but still schedules retry.
    String nextStatus = success ? "pending" : "failed";
    items.updateAfterSend(
        itemId, nextStatus, success ? null : trim(message, 1000), now, next, sendCount);
    TodoRemindSendLog logRow = new TodoRemindSendLog();
    logRow.setItemId(itemId);
    logRow.setChannel(channel == null ? "unknown" : channel);
    logRow.setSuccess(success);
    logRow.setMessage(trim(message, 1000));
    logRow.setSentAt(now);
    logRow.setCreateBy("todo-remind");
    logRow.setCreateTime(now);
    sendLogs.append(logRow);
  }

  /**
   * Scheduler entry: select pending → stub notifier → record. Zero work when disabled.
   *
   * @return number of send attempts
   */
  @Transactional(rollbackFor = Exception.class)
  public int sendPendingBatch() {
    if (!isEnabled()) {
      return 0;
    }
    String channel = resolveChannel();
    TodoRemindNotifier notifier = notifiers.require(channel);
    List<TodoRemindItem> pending = selectPending(resolveBatchLimit());
    int attempts = 0;
    for (TodoRemindItem item : pending) {
      attempts++;
      TodoRemindNotifyCommand command =
          new TodoRemindNotifyCommand(
              item.getId(),
              item.getBizModel(),
              item.getBizId(),
              item.getTaskKind(),
              item.getAssignee(),
              item.getTitle());
      try {
        TodoRemindNotifyResult result = notifier.notify(command);
        recordSendResult(item.getId(), result.success(), channel, result.message());
      } catch (RuntimeException ex) {
        log.warn(
            "[todo-remind] notifier threw, itemId={}, channel={}, err={}",
            item.getId(),
            channel,
            ex.toString());
        recordSendResult(item.getId(), false, channel, trim(ex.getMessage(), 1000));
      }
    }
    return attempts;
  }

  private String resolveChannel() {
    String configured = configs.selectConfigByKey(CONFIG_CHANNEL);
    if (configured != null && !configured.isBlank()) {
      return configured.trim();
    }
    return "log";
  }

  private int resolveBatchLimit() {
    String raw = configs.selectConfigByKey(CONFIG_BATCH_LIMIT);
    if (raw != null && !raw.isBlank()) {
      try {
        return Math.max(1, Math.min(Integer.parseInt(raw.trim()), 500));
      } catch (NumberFormatException ignored) {
        // fall through
      }
    }
    return 100;
  }

  private static String buildTitle(String bizModel, Long bizId, String taskKind) {
    return bizModel + "#" + bizId + ":" + taskKind;
  }

  private static String naturalKey(String bizModel, Long bizId, String taskKind, String assignee) {
    return bizModel + "|" + bizId + "|" + taskKind + "|" + assignee;
  }

  private static String trim(String value, int max) {
    if (value == null) {
      return null;
    }
    return value.length() <= max ? value : value.substring(0, max);
  }
}
