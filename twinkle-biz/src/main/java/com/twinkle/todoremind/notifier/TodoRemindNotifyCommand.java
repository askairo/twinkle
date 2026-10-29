package com.twinkle.todoremind.notifier;

/** Immutable payload handed to a Notifier SPI implementation. */
public record TodoRemindNotifyCommand(
    Long itemId,
    String bizModel,
    Long bizId,
    String taskKind,
    String assignee,
    String title) {}
