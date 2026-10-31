package com.twinkle.workbench.controller;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.workbench.appservice.PersonalWorkbenchAppService;
import com.twinkle.workbench.domain.assembler.PersonalTodoAssembler;
import com.twinkle.workbench.domain.vo.PersonalTodoResponse;
import com.twinkle.workbench.domain.vo.PersonalWorkbenchCapabilitiesVO;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Same personal summary for the business-action homepage and the global reminder. */
@RestController
@RequestMapping("/workbench")
@RequiredArgsConstructor
public class PersonalWorkbenchController extends BaseController {
  private final PersonalWorkbenchAppService workbench;

  /**
   * @return authenticated availability, not an action/data grant
   */
  @GetMapping("/capabilities")
  public ApiResult<PersonalWorkbenchCapabilitiesVO> capabilities() {
    return ApiResult.success("成功", workbench.capabilities());
  }

  /**
   * @param parameters reject external identities or misleading filters @return personal
   *     positive-action summary
   */
  @GetMapping("/todos")
  public PersonalTodoResponse todos(@RequestParam Map<String, String> parameters) {
    return PersonalTodoAssembler.response(workbench.summary(parameters));
  }
}
