package com.twinkle.todoremind.notifier;

/** Notifier outcome; failures are recorded, not swallowed silently. */
public record TodoRemindNotifyResult(boolean success, String message) {
  /**
   * @param message human-readable success note @return success result
   */
  public static TodoRemindNotifyResult ok(String message) {
    return new TodoRemindNotifyResult(true, message);
  }

  /**
   * @param message failure detail @return failed result
   */
  public static TodoRemindNotifyResult fail(String message) {
    return new TodoRemindNotifyResult(false, message);
  }
}
