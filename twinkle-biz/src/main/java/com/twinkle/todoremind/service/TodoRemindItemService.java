package com.twinkle.todoremind.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.todoremind.domain.TodoRemindItem;
import com.twinkle.todoremind.mapper.TodoRemindItemMapper;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Entity rules for reminder items. */
@Service
public class TodoRemindItemService extends ServiceImpl<TodoRemindItemMapper, TodoRemindItem> {
  /**
   * @param bizModel model @param bizId document @param taskKind action @param assignee username
   * @return existing row or null
   */
  @Transactional(readOnly = true)
  public TodoRemindItem findNatural(String bizModel, Long bizId, String taskKind, String assignee) {
    return lambdaQuery()
        .eq(TodoRemindItem::getBizModel, bizModel)
        .eq(TodoRemindItem::getBizId, bizId)
        .eq(TodoRemindItem::getTaskKind, taskKind)
        .eq(TodoRemindItem::getAssignee, assignee)
        .one();
  }

  /**
   * @param bizModel model @param bizId document
   * @return rows that are not closed
   */
  @Transactional(readOnly = true)
  public List<TodoRemindItem> listOpen(String bizModel, Long bizId) {
    return lambdaQuery()
        .eq(TodoRemindItem::getBizModel, bizModel)
        .eq(TodoRemindItem::getBizId, bizId)
        .ne(TodoRemindItem::getStatus, "closed")
        .list();
  }

  /**
   * @param now cutoff @param limit batch size
   * @return pending items due for send
   */
  @Transactional(readOnly = true)
  public List<TodoRemindItem> selectPending(Date now, int limit) {
    int capped = Math.max(1, Math.min(limit, 500));
    return lambdaQuery()
        .eq(TodoRemindItem::getStatus, "pending")
        .and(
            w ->
                w.isNull(TodoRemindItem::getNextSendTime)
                    .or()
                    .le(TodoRemindItem::getNextSendTime, now))
        .orderByAsc(TodoRemindItem::getId)
        .last("LIMIT " + capped)
        .list();
  }

  /**
   * @param entity new or updated item
   * @return whether saved
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean saveItem(TodoRemindItem entity) {
    return saveOrUpdate(entity);
  }

  /**
   * @param id item id @param status new status @param lastError optional error
   * @param lastSendTime send time @param nextSendTime next eligible time @param sendCount count
   */
  @Transactional(rollbackFor = Exception.class)
  public void updateAfterSend(
      Long id,
      String status,
      String lastError,
      Date lastSendTime,
      Date nextSendTime,
      int sendCount) {
    lambdaUpdate()
        .eq(TodoRemindItem::getId, id)
        .set(TodoRemindItem::getStatus, status)
        .set(TodoRemindItem::getLastError, lastError)
        .set(TodoRemindItem::getLastSendTime, lastSendTime)
        .set(TodoRemindItem::getNextSendTime, nextSendTime)
        .set(TodoRemindItem::getSendCount, sendCount)
        .update();
  }

  /**
   * @return items not yet closed (for resync)
   */
  @Transactional(readOnly = true)
  public List<TodoRemindItem> listNonClosed() {
    return lambdaQuery().ne(TodoRemindItem::getStatus, "closed").list();
  }

  /**
   * @param bizModel model @param bizId document
   * @return whether any row was updated
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean closeOpen(String bizModel, Long bizId) {
    return lambdaUpdate()
        .eq(TodoRemindItem::getBizModel, bizModel)
        .eq(TodoRemindItem::getBizId, bizId)
        .ne(TodoRemindItem::getStatus, "closed")
        .set(TodoRemindItem::getStatus, "closed")
        .update();
  }
}
