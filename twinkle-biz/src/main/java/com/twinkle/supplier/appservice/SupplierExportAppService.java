package com.twinkle.supplier.appservice;

import com.github.pagehelper.PageHelper;
import com.twinkle.common.appservice.ReportTaskAppService;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.supplier.domain.Supplier;
import com.twinkle.supplier.domain.assembler.SupplierExportAssembler;
import com.twinkle.supplier.domain.dto.SupplierQueryDTO;
import com.twinkle.supplier.domain.vo.SupplierExportRow;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 导出复用同一供应商列表授权与通用报表工具，不受当前页限制。 */
@Service
@RequiredArgsConstructor
public class SupplierExportAppService {
  private final SupplierAppService suppliers;
  private final ReportTaskAppService reports;
  @org.springframework.beans.factory.annotation.Value("${twinkle.report.page-size:1000}") private int pageSize=1000;

  /**
   * @param query 提交时的列表筛选，不接收客户端ID范围/页码
   * @return 已提交异步报表任务ID
   */
  public String export(SupplierQueryDTO query) {
    requirePermissions();var frozen=SupplierExportAssembler.snapshot(query);
    PageHelper.startPage(1,1);
    try {
      var first=suppliers.list(frozen);
      if(first instanceof com.github.pagehelper.Page<?> page&&page.getTotal()>ReportTaskAppService.MAX_ROWS)throw new ServiceException("导出最多10万条，请缩小筛选后重试。",400);
    } finally {PageHelper.clearPage();}
    return reports.export("供应商列表",Supplier.BIZ_MODEL,()->page(frozen),pageSize,SupplierExportRow.class).toString();
  }
  /**
   * @param frozen 不可被HTTP后续修改的查询快照
   * @return 工作线程当前权限下的一批记录
   */
  private List<SupplierExportRow> page(SupplierQueryDTO frozen) {
    requirePermissions();return SupplierExportAssembler.rows(suppliers.list(frozen));
  }
  /** 同列表/详情权限，不新增或扩大普通角色授权。 */
  private void requirePermissions() {
    SecurityUtils.requireLoginUser();
    if(!SecurityUtils.hasPermi("supplier:list")||!SecurityUtils.hasPermi("supplier:query"))throw new ServiceException("缺少供应商列表或读取权限，不能导出。",403);
  }
}
