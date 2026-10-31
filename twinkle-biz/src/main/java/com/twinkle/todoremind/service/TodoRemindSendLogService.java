package com.twinkle.todoremind.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.todoremind.domain.TodoRemindSendLog;
import com.twinkle.todoremind.mapper.TodoRemindSendLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Entity rules for send logs. */
@Service
public class TodoRemindSendLogService
    extends ServiceImpl<TodoRemindSendLogMapper, TodoRemindSendLog> {
  /**
   * @param log new send result row
   * @return whether inserted
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean append(TodoRemindSendLog log) {
    return save(log);
  }

  /**
   * @param itemId reminder item
   * @return latest log or null
   */
  @Transactional(readOnly = true)
  public TodoRemindSendLog latestForItem(Long itemId) {
    return lambdaQuery()
        .eq(TodoRemindSendLog::getItemId, itemId)
        .orderByDesc(TodoRemindSendLog::getId)
        .last("LIMIT 1")
        .one();
  }
}
