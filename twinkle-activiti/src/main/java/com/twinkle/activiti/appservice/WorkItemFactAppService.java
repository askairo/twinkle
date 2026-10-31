package com.twinkle.activiti.appservice;

import com.twinkle.activiti.domain.WorkItemFactFilter;
import com.twinkle.activiti.domain.assembler.WorkItemFactAssembler;
import com.twinkle.activiti.domain.vo.WorkItemFactVO;
import com.twinkle.activiti.service.WorkItemFactService;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Public current-caller active facts; businesses still enforce their own read policy. */
@Service
@RequiredArgsConstructor
public class WorkItemFactAppService {
  private final WorkItemFactService facts;

  /**
   * @param model registered model @param offset source offset @param limit bounded batch
   * @return grouped document/action facts ordered by business ID ascending, including across window
   *     boundaries
   */
  @Transactional(readOnly = true)
  public List<WorkItemFactVO> window(String model, long offset, int limit) {
    if (model == null
        || !Set.of("biz_example", "biz_application").contains(model)
        || offset < 0
        || limit < 1
        || limit > 500) throw new IllegalArgumentException("Invalid personal todo fact query");
    var actor = SecurityUtils.requireLoginUser();
    if (actor.getUser() == null || actor.getUsername() == null || actor.getUsername().isBlank())
      throw new ServiceException("请重新登录后查询待办。", 401);
    return WorkItemFactAssembler.views(
        facts.window(
            new WorkItemFactFilter(model, actor.getUsername(), actor.getUserId(), offset, limit)));
  }

  /**
   * @param model registered model @param action approve/resubmit or absent for a normal business
   *     list
   * @param people optional personParam, which may only name the current caller
   * @return exact current action IDs, null only for an ordinary unscoped business query
   */
  @Transactional(readOnly = true)
  public List<Long> personalTaskIds(String model, String action, List<Long> people) {
    var caller = SecurityUtils.requireLoginUser();
    if (action == null) {
      if (people != null && !people.isEmpty()) throw new ServiceException("人员待办筛选需指定事项。", 400);
      return null;
    }
    if (!Set.of("approve", "resubmit").contains(action)) throw new ServiceException("待办事项无效。", 400);
    if (people != null && (people.size() != 1 || !caller.getUserId().equals(people.getFirst())))
      throw new ServiceException("工作台只查询本人的待办。", 403);
    List<Long> ids = new ArrayList<>();
    long offset = 0, deadline = System.nanoTime() + 15_000_000_000L;
    for (; ; ) {
      if (System.nanoTime() > deadline || Thread.currentThread().isInterrupted())
        throw new ServiceException("待办筛选超时，请稍后重试。", 503);
      var rows = window(model, offset, 500);
      offset += rows.size();
      for (var row : rows) if (action.equals(row.taskKind())) ids.add(row.bizId());
      if (rows.size() < 500) return List.copyOf(ids);
    }
  }
}
