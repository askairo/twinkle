package com.twinkle.todoremind.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.todoremind.domain.TodoRemindRule;
import org.apache.ibatis.annotations.Mapper;

/** Reminder rule persistence. */
@Mapper
public interface TodoRemindRuleMapper extends BaseMapper<TodoRemindRule> {}
