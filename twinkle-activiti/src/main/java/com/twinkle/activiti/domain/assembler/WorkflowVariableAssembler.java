package com.twinkle.activiti.domain.assembler;

import com.twinkle.common.core.domain.entity.SysDictData;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Preserve the ERP role-dictionary variable contract without coupling business modules to concrete
 * approvers.
 */
public final class WorkflowVariableAssembler {
  /** No instances. */
  private WorkflowVariableAssembler() {}

  /**
   * Dictionary label is the role variable key, value is its configured assignee; trusted business
   * values have explicit precedence.
   *
   * @param roles enabled workflow-role dictionary rows @param business validated server business
   *     variables @return independent effective variables
   */
  public static Map<String, Object> merge(List<SysDictData> roles, Map<String, Object> business) {
    Map<String, Object> values = new HashMap<>();
    for (SysDictData role : roles) values.put(role.getDictLabel(), role.getDictValue());
    if (business != null) values.putAll(business);
    return values;
  }
}
