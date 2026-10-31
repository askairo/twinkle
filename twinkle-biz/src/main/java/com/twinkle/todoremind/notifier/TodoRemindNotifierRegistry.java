package com.twinkle.todoremind.notifier;

import com.twinkle.common.exception.ServiceException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Resolves Notifier SPI beans by channel key. */
@Component
public class TodoRemindNotifierRegistry {
  private final Map<String, TodoRemindNotifier> byChannel;

  /**
   * @param notifiers all Spring-registered channels
   */
  public TodoRemindNotifierRegistry(List<TodoRemindNotifier> notifiers) {
    this.byChannel =
        notifiers.stream()
            .collect(
                Collectors.toMap(
                    TodoRemindNotifier::channel,
                    Function.identity(),
                    (a, b) -> {
                      throw new IllegalStateException(
                          "Duplicate TodoRemindNotifier channel: " + a.channel());
                    }));
  }

  /**
   * @param channel configured channel key
   * @return notifier
   */
  public TodoRemindNotifier require(String channel) {
    String key = channel == null || channel.isBlank() ? "log" : channel.trim();
    TodoRemindNotifier notifier = byChannel.get(key);
    if (notifier == null) {
      throw new ServiceException("未知待办提醒通道：" + key + "。请使用 noop/log/inapp 或注册新的 Notifier SPI。");
    }
    return notifier;
  }
}
