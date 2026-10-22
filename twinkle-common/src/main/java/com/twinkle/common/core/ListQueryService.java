package com.twinkle.common.core;

import java.util.List;

@FunctionalInterface
public interface ListQueryService<T, V> {

    /**
     * 根据传入的参数获取关联的值列表
     * 此方法旨在为给定的键返回一组值，这些值可以是任意类型
     *
     * @param t 传入的键，用于查找关联的值列表这个参数是泛型的，可以根据需要表示任何类型
     * @return 返回一个值的列表，这些值与传入的键关联如果找不到关联的值，可能返回一个空列表
     */
    List<V> list(T t);

}
