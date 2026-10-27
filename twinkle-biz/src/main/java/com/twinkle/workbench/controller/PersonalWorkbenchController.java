package com.twinkle.workbench.controller;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.workbench.appservice.PersonalWorkbenchAppService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Same personal summary for the business-action homepage and the global reminder. */
@RestController
@RequestMapping("/workbench")
@RequiredArgsConstructor
public class PersonalWorkbenchController extends BaseController {
  private final PersonalWorkbenchAppService workbench;
  /** @return authenticated availability, not an action/data grant */
  @GetMapping("/capabilities")
  public AjaxResult capabilities(){return AjaxResult.success("成功",workbench.capabilities());}
  /** @param parameters reject external identities or misleading filters @return personal positive-action summary */
  @GetMapping("/todos")
  public AjaxResult todos(@RequestParam Map<String,String> parameters){var summary=workbench.summary(parameters);var result=AjaxResult.success("成功",summary.groups());result.put("todoTotal",summary.total());return result;}
}
