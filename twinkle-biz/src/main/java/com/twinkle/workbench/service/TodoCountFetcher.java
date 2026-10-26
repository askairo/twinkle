package com.twinkle.workbench.service;

import com.twinkle.workbench.vo.TodoVO;

/**
 * 查询代办数量
 *
 * @author twinkle
 * @date 2026-10-26
 */
public interface TodoCountFetcher {

    /**
     * 查询特定业务类型的待办事项数量。
     *
     * @return 结果
     */
    TodoVO fetchTodoCounts(Long userId);

    /**
     * 查询特定业务类型的待办事项数量(他人的)。
     *
     * @return 结果
     */
    TodoVO otherTodoCounts(Long userId);

}

