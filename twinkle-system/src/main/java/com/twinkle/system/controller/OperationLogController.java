package com.twinkle.system.controller;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.system.domain.BizOperationLog;
import com.twinkle.system.domain.BizOperationLogAssembler;
import com.twinkle.system.domain.vo.BizOperationLogVO;
import com.twinkle.system.service.IBizOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 业务操作日志Controller
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Tag(name = "操作日志")
@RestController
@RequestMapping("/system/operationLog")
public class OperationLogController extends BaseController {
  @Autowired private IBizOperationLogService bizOperationLogService;

  @Operation(summary = "业务操作日志")
  @GetMapping(value = "/{bizModel}/{id}")
  public AjaxResultNew<List<BizOperationLogVO>> list(
      @Parameter(name = "bizModel", required = true) @PathVariable("bizModel") String bizModel,
      @Parameter(name = "id", required = true) @PathVariable("id") Long id) {
    List<BizOperationLog> logs =
        bizOperationLogService.selectBizOperationLogList(
            BizOperationLog.builder().bizId(id).bizModel(bizModel).build());
    return AjaxResultNew.success(BizOperationLogAssembler.toVOs(logs));
  }
}

