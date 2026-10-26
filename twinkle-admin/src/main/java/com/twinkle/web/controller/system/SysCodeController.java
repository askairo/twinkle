package com.twinkle.web.controller.system;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.system.service.ISysCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统编码规则Controller
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Tag(name = "系统编码")
@RestController
@RequestMapping("/system/code")
public class SysCodeController extends BaseController {
  @Autowired private ISysCodeService sysCodeService;

  @GetMapping("/generateCode")
  @Operation(summary = "生成编码")
  public AjaxResult generateCode(@Parameter(name = "code") @RequestParam("code") String code) {
    return AjaxResult.success(sysCodeService.generateCode(code));
  }
}

