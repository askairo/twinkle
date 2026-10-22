package com.twinkle.common.async.wrapper;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AsyncResultWrapper<T> {
  private final boolean success;
  private final T data;
  private final String source;
  private final Throwable ex;


  public static <T> AsyncResultWrapper<T> success(T data, String source) {
    return new AsyncResultWrapper<T>(true, data, source, null);
  }

  public static <T> AsyncResultWrapper<T> failure(String source, Throwable ex) {
    return new AsyncResultWrapper<T>(false, null, source, ex);
  }
}


