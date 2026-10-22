package com.twinkle.workbench.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
@Data
@Schema(description = "待办列表，包含我的待办和他人待办")
public class TodoList {
    @Schema(description = "我的待办")
    private List<TodoVO> myTodoList;

    @Schema(description = "他人的待办")
    private List<TodoVO> otherTodoList;
}

