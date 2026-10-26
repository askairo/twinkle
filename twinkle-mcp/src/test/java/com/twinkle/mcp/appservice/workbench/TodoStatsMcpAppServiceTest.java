package com.twinkle.mcp.appservice.workbench;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.twinkle.workbench.service.TodoCountFetcher;
import com.twinkle.workbench.vo.TodoVO;
import java.util.List;
import org.junit.jupiter.api.Test;

class TodoStatsMcpAppServiceTest {

  @Test
  void requiresUserId() {
    TodoStatsMcpAppService service = new TodoStatsMcpAppService(List.of());
    assertThrows(IllegalArgumentException.class, () -> service.getTodoCounts(null, false));
  }

  @Test
  void aggregatesMyAndOtherTodos() {
    TodoCountFetcher fetcher =
        new TodoCountFetcher() {
          @Override
          public TodoVO fetchTodoCounts(Long userId) {
            return TodoVO.builder()
                .sn(1)
                .businessName("Supplier")
                .businessKey("supplier")
                .pendingCount(2)
                .build();
          }

          @Override
          public TodoVO otherTodoCounts(Long userId) {
            return TodoVO.builder()
                .sn(2)
                .businessName("Supplier")
                .businessKey("supplier")
                .pendingCount(5)
                .dataType(1)
                .build();
          }
        };

    TodoStatsMcpAppService service = new TodoStatsMcpAppService(List.of(fetcher));
    TodoStatsMcpAppService.TodoCountsResult mineOnly = service.getTodoCounts(9L, false);
    assertEquals(9L, mineOnly.userId());
    assertEquals(1, mineOnly.myTodoList().size());
    assertEquals(2, mineOnly.myTodoList().get(0).pendingCount());
    assertTrue(mineOnly.otherTodoList().isEmpty());

    TodoStatsMcpAppService.TodoCountsResult withOther = service.getTodoCounts(9L, true);
    assertEquals(1, withOther.otherTodoList().size());
    assertEquals(5, withOther.otherTodoList().get(0).pendingCount());
  }

  @Test
  void emptyFetchersYieldEmptyLists() {
    TodoStatsMcpAppService service = new TodoStatsMcpAppService(null);
    TodoStatsMcpAppService.TodoCountsResult result = service.getTodoCounts(1L, true);
    assertTrue(result.myTodoList().isEmpty());
    assertTrue(result.otherTodoList().isEmpty());
  }
}
