package com.twinkle.todoremind.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.todoremind.domain.TodoRemindItem;
import org.apache.ibatis.annotations.Mapper;

/** Reminder item persistence. */
@Mapper
public interface TodoRemindItemMapper extends BaseMapper<TodoRemindItem> {}
