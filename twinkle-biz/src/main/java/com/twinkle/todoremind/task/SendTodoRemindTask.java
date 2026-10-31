package com.twinkle.todoremind.task;

import com.twinkle.todoremind.appservice.TodoRemindAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Quartz invoke target {@code todoRemindTask.sendPending()}. Respects {@code todo.remind.enabled};
 * default OFF means zero side effects even if the job is resumed.
 */
@Component("todoRemindTask")
@RequiredArgsConstructor
public class SendTodoRemindTask {
  private final TodoRemindAppService todoRemind;

  /**
   * Process due pending reminders via the configured Notifier stub.
   *
   * @return human-readable attempt summary for job log
   */
  public String sendPending() {
    int attempts = todoRemind.sendPendingBatch();
    return "todo-remind attempts=" + attempts + " enabled=" + todoRemind.isEnabled();
  }
}
