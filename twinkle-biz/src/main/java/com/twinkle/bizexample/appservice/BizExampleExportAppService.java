package com.twinkle.bizexample.appservice;

import com.github.pagehelper.PageHelper;
import com.twinkle.bizexample.domain.BizExample;
import com.twinkle.bizexample.domain.assembler.BizExampleExportAssembler;
import com.twinkle.bizexample.domain.dto.BizExampleQueryDTO;
import com.twinkle.bizexample.domain.vo.BizExampleExportRow;
import com.twinkle.common.appservice.ReportTaskAppService;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 导出复用同一业务功能示例列表授权与通用报表工具，不受当前页限制；导出行走字段权限注解路径。 */
@Service
@RequiredArgsConstructor
public class BizExampleExportAppService {
  private final BizExampleAppService bizExamples;
  private final ReportTaskAppService reports;
  private final BizExampleFieldPermissionGate fieldPermissionGate;

  @org.springframework.beans.factory.annotation.Value("${twinkle.report.page-size:1000}")
  private int pageSize = 1000;

  /**
   * @param query 提交时的列表筛选，不接收客户端ID范围/页码
   * @return 已提交异步报表任务ID
   */
  public String export(BizExampleQueryDTO query) {
    requirePermissions();
    var frozen = BizExampleExportAssembler.snapshot(query);
    PageHelper.startPage(1, 1);
    try {
      var first = bizExamples.list(frozen);
      if (first instanceof com.github.pagehelper.Page<?> page
          && page.getTotal() > ReportTaskAppService.MAX_ROWS)
        throw new ServiceException("导出最多10万条，请缩小筛选后重试。", 400);
    } finally {
      PageHelper.clearPage();
    }
    return reports
        .export(
            "业务功能示例列表",
            BizExample.BIZ_MODEL,
            () -> page(frozen),
            pageSize,
            BizExampleExportRow.class)
        .toString();
  }

  /**
   * @param frozen 不可被HTTP后续修改的查询快照
   * @return 工作线程当前权限下的一批记录（已按字段权限注解路径掩码）
   */
  private List<BizExampleExportRow> page(BizExampleQueryDTO frozen) {
    requirePermissions();
    return fieldPermissionGate.maskExportRows(
        BizExampleExportAssembler.rows(bizExamples.list(frozen)));
  }

  /** 同列表/详情权限，不新增或扩大普通角色授权。 */
  private void requirePermissions() {
    SecurityUtils.requireLoginUser();
    if (!SecurityUtils.hasPermi("bizExample:list") || !SecurityUtils.hasPermi("bizExample:query"))
      throw new ServiceException("缺少业务功能示例列表或读取权限，不能导出。", 403);
  }
}
