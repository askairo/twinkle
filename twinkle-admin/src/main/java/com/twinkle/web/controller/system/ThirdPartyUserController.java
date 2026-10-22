package com.twinkle.web.controller.system;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.system.domain.dto.dingtalk.DingtalkUser;
import com.twinkle.system.service.DingTalkUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 第三方用户
 */
@Tag(name = "第三方用户")
@RestController
@RequestMapping("/thirdparty")
public class ThirdPartyUserController extends BaseController {
  @Autowired private DingTalkUserService dingTalkUserService;

  /** 获取钉钉用户列表 */
  @Operation(summary = "获取钉钉所有用户")
  @GetMapping("/dingtalk/user")
  public AjaxResultNew<List<DingtalkUser>> dingtalkUsers() {
    return AjaxResultNew.success(dingTalkUserService.getAllUsers());
  }
}
