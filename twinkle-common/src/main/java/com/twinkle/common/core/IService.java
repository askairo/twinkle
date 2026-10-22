package com.twinkle.common.core;

public interface IService<T> {
    T selectById(Long id);
}

