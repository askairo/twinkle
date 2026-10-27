package com.twinkle.web.controller.system;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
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

  /** @param code 编码规则标识 @return 保持历史生成值位于msg的响应 */
  @GetMapping("/generateCode")
  @Operation(summary = "生成编码")
  public AjaxResultNew<Void> generateCode(@Parameter(name = "code") @RequestParam("code") String code) {
    return AjaxResultNew.success(sysCodeService.generateCode(code), null);
  }
}

