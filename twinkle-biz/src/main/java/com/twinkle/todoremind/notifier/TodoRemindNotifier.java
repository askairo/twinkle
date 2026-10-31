package com.twinkle.todoremind.notifier;

/**
 * Pluggable notification channel. Core sync/send must not hard-bind any vendor (DingTalk etc.). New
 * channels implement this interface and register as Spring beans.
 */
public interface TodoRemindNotifier {
  /**
   * @return stable channel key matched by todo.remind.channel / rule.channel
   */
  String channel();

  /**
   * Deliver one reminder. Implementations must not throw for ordinary delivery failure; return
   * fail(). Unexpected infra faults may throw and are recorded by AppService then rethrown only if
   * fatal to the batch runner.
   *
   * @param command reminder payload
   * @return delivery outcome
   */
  TodoRemindNotifyResult notify(TodoRemindNotifyCommand command);
}
