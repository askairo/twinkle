package com.twinkle.todoremind.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.todoremind.domain.TodoRemindSendLog;
import org.apache.ibatis.annotations.Mapper;

/** Reminder send-log persistence. */
@Mapper
public interface TodoRemindSendLogMapper extends BaseMapper<TodoRemindSendLog> {}
