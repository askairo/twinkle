package com.twinkle.workbench.domain.assembler;

import com.twinkle.common.constant.HttpStatus;
import com.twinkle.workbench.domain.vo.PersonalTodoGroupVO;
import com.twinkle.workbench.domain.vo.PersonalTodoResponse;
import com.twinkle.workbench.domain.vo.PersonalTodoSummaryVO;
import com.twinkle.workbench.domain.vo.PersonalWorkbenchCapabilitiesVO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Pure personal action presentation mapping, without navigation URLs or auth decisions. */
public final class PersonalTodoAssembler {
  /** No instances. */
  private PersonalTodoAssembler() {}

  /**
   * @return version2 denotes the personal positive-action contract, not the removed three-view list
   */
  public static PersonalWorkbenchCapabilitiesVO capabilities() {
    return new PersonalWorkbenchCapabilitiesVO(true, 2, "personal-actions", true, true);
  }

  /**
   * @param groups authorized positive groups @param total authorized distinct documents @return
   *     immutable same-snapshot projection
   */
  public static PersonalTodoSummaryVO summary(List<PersonalTodoGroupVO> groups, long total) {
    return new PersonalTodoSummaryVO(List.copyOf(groups), total);
  }

  /**
   * @param summary authorized same-snapshot summary @return explicitly typed version2 wire response
   */
  public static PersonalTodoResponse response(PersonalTodoSummaryVO summary) {
    var result = new PersonalTodoResponse();
    result.setCode(HttpStatus.SUCCESS);
    result.setMsg("成功");
    result.setData(summary.groups());
    result.setTodoTotal(summary.total());
    return result;
  }

  /**
   * @param business registered type @param counts distinct-document action counts @return nonempty
   *     group or null
   */
  public static PersonalTodoGroupVO group(String business, Map<String, Long> counts) {
    var actions = new ArrayList<PersonalTodoGroupVO.Action>();
    for (String key : List.of("approve", "resubmit")) {
      long count = counts.getOrDefault(key, 0L);
      if (count > 0)
        actions.add(
            new PersonalTodoGroupVO.Action(key, "approve".equals(key) ? "待我审批" : "退回待修改", count));
    }
    if (!"bizExample".equals(business) || actions.isEmpty()) return null;
    return new PersonalTodoGroupVO(business, "业务功能示例", List.copyOf(actions));
  }
}
