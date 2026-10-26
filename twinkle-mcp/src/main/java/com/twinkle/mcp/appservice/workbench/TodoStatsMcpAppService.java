package com.twinkle.mcp.appservice.workbench;

import com.twinkle.workbench.service.TodoCountFetcher;
import com.twinkle.workbench.vo.TodoVO;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** MCP todo statistics app service: aggregates TodoCountFetcher counts only; never sends messages. */
@Service
public class TodoStatsMcpAppService {
  private final List<TodoCountFetcher> todoCountFetchers;

  public TodoStatsMcpAppService(
      @Autowired(required = false) List<TodoCountFetcher> todoCountFetchers) {
    this.todoCountFetchers = todoCountFetchers == null ? List.of() : todoCountFetchers;
  }

  /**
   * Query todo counts for a user.
   *
   * @param userId required user id
   * @param includeOther when true, also return other-people todo aggregates
   */
  public TodoCountsResult getTodoCounts(Long userId, Boolean includeOther) {
    if (userId == null) {
      throw new IllegalArgumentException("userId is required");
    }
    List<TodoCountItem> myTodoList =
        todoCountFetchers.stream()
            .map(fetcher -> fetcher.fetchTodoCounts(userId))
            .filter(TodoVO::areCountsNotNull)
            .sorted(todoSnComparator())
            .map(this::toItem)
            .toList();
    List<TodoCountItem> otherTodoList = List.of();
    if (Boolean.TRUE.equals(includeOther)) {
      otherTodoList =
          todoCountFetchers.stream()
              .map(fetcher -> fetcher.otherTodoCounts(userId))
              .filter(TodoVO::areCountsNotNull)
              .sorted(todoSnComparator())
              .map(this::toItem)
              .toList();
    }
    return new TodoCountsResult(userId, myTodoList, otherTodoList);
  }

  private Comparator<TodoVO> todoSnComparator() {
    return Comparator.comparing(TodoVO::getSn, Comparator.nullsLast(Integer::compareTo));
  }

  private TodoCountItem toItem(TodoVO vo) {
    return new TodoCountItem(
        vo.getSn(),
        vo.getBusinessName(),
        vo.getBusinessKey(),
        vo.getDraftCount(),
        vo.getReiteratedCount(),
        vo.getPendingCount(),
        vo.getToBeSignedCount(),
        vo.getToBeFulfilledCount(),
        vo.getOverdueSkuCount(),
        vo.getPendingSampleCount(),
        vo.getPendingConfirmerCount(),
        vo.getPendingSealingCount(),
        vo.getPendingCleanerCount(),
        vo.getToBeSupplemented(),
        vo.getPendingAcceptance(),
        vo.getPendingSelected(),
        vo.getPendingContainerLoading(),
        vo.getPending(),
        vo.getDataType());
  }

  public record TodoCountsResult(
      Long userId, List<TodoCountItem> myTodoList, List<TodoCountItem> otherTodoList) {
    public TodoCountsResult {
      Objects.requireNonNull(userId, "userId");
      myTodoList = myTodoList == null ? List.of() : List.copyOf(myTodoList);
      otherTodoList = otherTodoList == null ? List.of() : List.copyOf(otherTodoList);
    }
  }

  public record TodoCountItem(
      Integer sn,
      String businessName,
      String businessKey,
      Integer draftCount,
      Integer reiteratedCount,
      Integer pendingCount,
      Integer toBeSignedCount,
      Integer toBeFulfilledCount,
      Integer overdueSkuCount,
      Integer pendingSampleCount,
      Integer pendingConfirmerCount,
      Integer pendingSealingCount,
      Integer pendingCleanerCount,
      Integer toBeSupplemented,
      Integer pendingAcceptance,
      Integer pendingSelected,
      Integer pendingContainerLoading,
      Integer pending,
      Integer dataType) {}
}
