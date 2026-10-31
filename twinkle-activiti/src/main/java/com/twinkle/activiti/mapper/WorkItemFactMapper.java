package com.twinkle.activiti.mapper;

import com.twinkle.activiti.domain.WorkItemFact;
import com.twinkle.activiti.domain.WorkItemFactFilter;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/** Engine-owned personal fact query; does not join private business tables. */
@Mapper
public interface WorkItemFactMapper {
  /**
   * @param filter trusted personal query @return bounded, grouped ordered window
   */
  List<WorkItemFact> window(WorkItemFactFilter filter);
}
