package com.twinkle.common.controller;

import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.domain.VO.ReportTaskVO;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.service.IReportTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 描述: 报告任务Controller
 *
 * <p>创建日期: 2025-11-28
 *
 * @author dingsheng
 */
@Tag(name = "报告任务")
@RestController
@RequestMapping("/common/report")
public class ReportTaskController extends BaseController {
  @Autowired private IReportTaskService reportTaskService;

  @Operation(summary = "列表")
  @Log(title = "报告任务-列表", businessType = BusinessType.QUERY, isSaveResponseData = false)
  @PostMapping("/list")
  public TableDataInfo<List<ReportTaskVO>> list(
      @Valid @RequestBody ReportTaskQueryDTO reportTaskQueryDTO) {
    startPage();
    List<ReportTaskVO> list = reportTaskService.list(reportTaskQueryDTO);
    return getDataTable(list);
  }
}

