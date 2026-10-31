package com.twinkle.common.controller;

import com.twinkle.common.appservice.ExportCenterAppService;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.domain.VO.ReportCapabilitiesVO;
import com.twinkle.common.domain.VO.ReportDownloadVO;
import com.twinkle.common.domain.VO.ReportTaskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 本人导出中心HTTP边界，不直接调用持久化服务。 */
@RestController
@RequestMapping("/common/report")
@Tag(name = "导出中心")
@RequiredArgsConstructor
public class ReportTaskController extends BaseController {
  private final ExportCenterAppService center;

  /**
   * @return 当前服务是否支持新导出中心
   */
  @GetMapping("/capabilities")
  public ApiResult<ReportCapabilitiesVO> capabilities() {
    return ApiResult.success(center.capabilities());
  }

  /**
   * @param query 白名单筛选；分页由BaseController统一处理
   * @return 本人的真实分页
   */
  @PostMapping("/list")
  @Operation(summary = "本人导出任务分页")
  public PageResult<List<ReportTaskVO>> list(@Valid @RequestBody ReportTaskQueryDTO query) {
    startPage();
    return getDataTable(center.list(query));
  }

  /**
   * @param id 本人任务ID
   * @return 当前状态
   */
  @GetMapping("/{id}")
  public ApiResult<ReportTaskVO> detail(@PathVariable Long id) {
    return ApiResult.success(center.detail(id));
  }

  /**
   * @param id 本人成功任务ID
   * @param response 禁止缓存签名响应，不记录响应日志
   * @return 即时授权的60秒下载链接
   */
  @PostMapping("/{id}/download-link")
  @Operation(summary = "获取本人报表短时下载链接")
  public ApiResult<ReportDownloadVO> download(@PathVariable Long id, HttpServletResponse response) {
    response.setHeader("Cache-Control", "no-store");
    response.setHeader("Pragma", "no-cache");
    return ApiResult.success(center.download(id));
  }
}
