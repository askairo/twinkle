package com.twinkle.todoremind.notifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Default stub: log only, no external vendor call. */
@Component
public class LogTodoRemindNotifier implements TodoRemindNotifier {
  private static final Logger log = LoggerFactory.getLogger(LogTodoRemindNotifier.class);

  @Override
  public String channel() {
    return "log";
  }

  @Override
  public TodoRemindNotifyResult notify(TodoRemindNotifyCommand command) {
    log.info(
        "[todo-remind] stub notify, itemId={}, bizModel={}, bizId={}, taskKind={}, assignee={}, title={}",
        command.itemId(),
        command.bizModel(),
        command.bizId(),
        command.taskKind(),
        command.assignee(),
        command.title());
    return TodoRemindNotifyResult.ok("logged");
  }
}
