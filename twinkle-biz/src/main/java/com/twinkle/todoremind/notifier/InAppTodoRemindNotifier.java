package com.twinkle.todoremind.notifier;

import org.springframework.stereotype.Component;

/** In-app placeholder stub; persistence of send_log is the observable side effect. */
@Component
public class InAppTodoRemindNotifier implements TodoRemindNotifier {
  @Override
  public String channel() {
    return "inapp";
  }

  @Override
  public TodoRemindNotifyResult notify(TodoRemindNotifyCommand command) {
    return TodoRemindNotifyResult.ok("inapp-stub");
  }
}
