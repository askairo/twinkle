package com.twinkle.workbench.controller;

import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.workbench.service.TodoCountFetcher;
import com.twinkle.workbench.vo.TodoList;
import com.twinkle.workbench.vo.TodoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "工作台")
@RestController
@RequestMapping("/workbench")
public class WorkbenchController extends BaseController {

  // A new scaffold may have no business plugins yet; an empty workbench is valid.
  @Autowired(required = false) private List<TodoCountFetcher> todoCountFetchers = List.of();

  /*待办列表*/
  @Operation(summary = "当前用户的待办列表", description = "统计待重申和待审批的数据，返回包括“我的”和“他人的”")
  @Log(title = "工作台-当前用户的待办列表", businessType = BusinessType.QUERY, isSaveResponseData = false)
@GetMapping("/list")
  public AjaxResultNew<TodoList> list() {
    TodoList todoList = new TodoList();
    long userId = SecurityUtils.getUserId();
    todoList.setMyTodoList(
        todoCountFetchers.stream()
            .map(item -> item.fetchTodoCounts(userId))
            .filter(TodoVO::areCountsNotNull)
            .collect(Collectors.toList()));
    todoList.setOtherTodoList(
        todoCountFetchers.stream()
            .map(item -> item.otherTodoCounts(userId))
            .filter(TodoVO::areCountsNotNull)
            .collect(Collectors.toList()));
    // 排序 根据TodoVO的sn属性
    todoList.getMyTodoList().sort((o1, o2) -> o1.getSn() - o2.getSn());
    todoList.getOtherTodoList().sort((o1, o2) -> o1.getSn() - o2.getSn());
    return AjaxResultNew.success(todoList);
  }

  /*待办列表*/
  @Operation(summary = "某个用户的待办列表", description = "统计待重申和待审批的数据，返回包括“我的”")
  @GetMapping("/{userId}/list")
  public AjaxResultNew<TodoList> list(@PathVariable("userId") Long userId) {
    TodoList todoList = new TodoList();
    todoList.setMyTodoList(
        todoCountFetchers.stream()
            .map(item -> item.fetchTodoCounts(userId))
            .filter(TodoVO::areCountsNotNull)
            .collect(Collectors.toList()));
    todoList.getMyTodoList().sort((o1, o2) -> o1.getSn() - o2.getSn());
    return AjaxResultNew.success(todoList);
  }
}

