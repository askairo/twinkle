package com.twinkle.todoremind.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.todoremind.domain.TodoRemindRule;
import com.twinkle.todoremind.mapper.TodoRemindRuleMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Entity rules for reminder configuration. */
@Service
public class TodoRemindRuleService extends ServiceImpl<TodoRemindRuleMapper, TodoRemindRule> {
  /**
   * @param bizModel registered model
   * @return enabled rule or null
   */
  @Transactional(readOnly = true)
  public TodoRemindRule findEnabledByModel(String bizModel) {
    return lambdaQuery()
        .eq(TodoRemindRule::getBizModel, bizModel)
        .eq(TodoRemindRule::getEnabled, true)
        .last("LIMIT 1")
        .one();
  }

  /**
   * @return all non-deleted rules
   */
  @Transactional(readOnly = true)
  public List<TodoRemindRule> listAll() {
    return lambdaQuery().list();
  }
}
