package com.twinkle.activiti.service;

import com.twinkle.activiti.domain.WorkItemFact;
import com.twinkle.activiti.domain.WorkItemFactFilter;
import com.twinkle.activiti.mapper.WorkItemFactMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Entity-only engine fact persistence boundary. */
@Service
@RequiredArgsConstructor
public class WorkItemFactService {
  private final WorkItemFactMapper mapper;

  /**
   * @param filter trusted entity query @return bounded fact window
   */
  public List<WorkItemFact> window(WorkItemFactFilter filter) {
    return mapper.window(filter);
  }
}
