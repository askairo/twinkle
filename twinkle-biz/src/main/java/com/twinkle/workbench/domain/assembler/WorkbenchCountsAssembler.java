package com.twinkle.workbench.domain.assembler;

import com.twinkle.workbench.domain.vo.WorkbenchCountsVO;
import com.twinkle.workbench.vo.TodoVO;
import java.util.List;

/** 工作台计数白名单转换，不引入用户身份或权限判断。 */
public final class WorkbenchCountsAssembler {
  /** 禁止实例化静态转换器。 */
  private WorkbenchCountsAssembler() {}

  /**
   * @param userId 由AppService确认的当前用户
   * @param values 已按业务顺序排列的本人计数
   * @return 不可变计数响应
   */
  public static WorkbenchCountsVO result(Long userId, List<TodoVO> values) {
    return new WorkbenchCountsVO(
        userId, values.stream().map(WorkbenchCountsAssembler::item).toList(), List.of());
  }

  /**
   * @param vo 插件计数
   * @return 白名单响应项
   */
  private static WorkbenchCountsVO.Item item(TodoVO vo) {
    return new WorkbenchCountsVO.Item(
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
}
