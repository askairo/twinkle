package com.twinkle.common.async.wrapper;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.function.Supplier;

@Getter
@AllArgsConstructor
public class AsyncTaskWrapper<T> {
    private Supplier<T> task;
    private String source;

    public static <T> AsyncTaskWrapper<T> of(Supplier<T> task, String source) {
        return new AsyncTaskWrapper<>(task, source);
    }
}

