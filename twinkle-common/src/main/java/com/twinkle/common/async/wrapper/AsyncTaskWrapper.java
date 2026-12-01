package com.twinkle.common.async.wrapper;

import java.util.function.Supplier;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AsyncTaskWrapper<T> {
  private Supplier<T> task;
  private String source;

  public static <T> AsyncTaskWrapper<T> of(Supplier<T> task, String source) {
    return new AsyncTaskWrapper<>(task, source);
  }
}
