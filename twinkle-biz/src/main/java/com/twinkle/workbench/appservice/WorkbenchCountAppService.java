package com.twinkle.workbench.appservice;

import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.workbench.domain.assembler.WorkbenchCountsAssembler;
import com.twinkle.workbench.domain.vo.WorkbenchCountsVO;
import com.twinkle.workbench.service.TodoCountFetcher;
import com.twinkle.workbench.vo.TodoVO;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 工作台公共只读编排入口；MCP不能通过外部ID提升到他人统计。 */
@Service
@Transactional(readOnly = true)
public class WorkbenchCountAppService {
  private final List<TodoCountFetcher> fetchers;

  /**
   * @param fetchers 本模块的业务计数扩展点，尚无插件时允许为空
   */
  public WorkbenchCountAppService(@Autowired(required = false) List<TodoCountFetcher> fetchers) {
    this.fetchers = fetchers == null ? List.of() : List.copyOf(fetchers);
  }

  /**
   * @param userId 必须与当前已认证用户一致，不接受代理查询
   * @param includeOther 必须为false或省略；跨用户统计暂不开放
   * @return 本人业务计数，保持既有响应字段
   */
  public WorkbenchCountsVO getMyCounts(Long userId, Boolean includeOther) {
    Long callerId = SecurityUtils.requireLoginUser().getUserId();
    if (userId == null) throw new IllegalArgumentException("userId is required");
    if (!callerId.equals(userId) || Boolean.TRUE.equals(includeOther)) {
      throw new AccessDeniedException("只能查询本人的待办统计，不开放他人统计");
    }
    var values =
        fetchers.stream()
            .map(fetcher -> fetcher.fetchTodoCounts(callerId))
            .filter(Objects::nonNull)
            .filter(TodoVO::areCountsNotNull)
            .sorted(Comparator.comparing(TodoVO::getSn, Comparator.nullsLast(Integer::compareTo)))
            .toList();
    return WorkbenchCountsAssembler.result(callerId, values);
  }
}
