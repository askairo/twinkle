package com.twinkle.todoremind.notifier;

import org.springframework.stereotype.Component;

/** Explicit no-op channel for dry-run; records success without side effects. */
@Component
public class NoOpTodoRemindNotifier implements TodoRemindNotifier {
  @Override
  public String channel() {
    return "noop";
  }

  @Override
  public TodoRemindNotifyResult notify(TodoRemindNotifyCommand command) {
    return TodoRemindNotifyResult.ok("noop");
  }
}
