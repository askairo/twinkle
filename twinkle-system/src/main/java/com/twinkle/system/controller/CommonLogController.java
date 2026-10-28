package com.twinkle.system.controller;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.system.domain.CommonLog;
import com.twinkle.system.domain.dto.CommonLogQueryDTO;
import com.twinkle.system.domain.vo.CommonLogVO;
import com.twinkle.system.service.ICommonLogService;
import com.twinkle.system.utils.Logger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 描述: 通用日志Controller
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Tag(name = "通用日志")
@RestController
@RequestMapping("/system/log")
public class CommonLogController extends BaseController {
  @Autowired private ICommonLogService commonLogService;

  @Operation(summary = "列表")
  @PostMapping("/list")
  public PageResult<List<CommonLogVO>> list(@Valid @RequestBody CommonLogQueryDTO commonLogQueryDTO) {
    startPage();
    List<CommonLogVO> list = commonLogService.list(commonLogQueryDTO);
    return getDataTable(list);
  }

  @Operation(summary = "详情")
  @GetMapping("/{id}")
  public ApiResult<CommonLog> getInfo(@PathVariable("id") Long id) {
    return ApiResult.success(commonLogService.getById(id));
  }

  @Operation(summary = "列表")
  @PostMapping("/test")
  public ApiResult<Void> asyncAdd() {
    Logger.info("search", "bizModel", "content");
    Logger.error("search", "bizModel", "content", "exception");
    Logger.warn("search", "bizModel", "content", "exception");
    Logger.debug("search", "bizModel", "content");
    return ApiResult.success();
  }
}

