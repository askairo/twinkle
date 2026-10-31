package com.twinkle.system.controller;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.system.appservice.PersonPickerAppService;
import com.twinkle.system.domain.dto.PersonPickerQueryDTO;
import com.twinkle.system.domain.vo.PersonCandidateVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 业务选人 HTTP 边界。登录即可调用；不要求 system:user:list，不能替代用户管理。 */
@Tag(name = "业务选人")
@RestController
@RequestMapping("/system/person-picker")
@RequiredArgsConstructor
public class PersonPickerController extends BaseController {
  private final PersonPickerAppService persons;

  /**
   * @param keyword 账号或显示名关键词
   * @param limit 返回上限
   * @return 启用账号白名单候选
   */
  @GetMapping("/search")
  @Operation(summary = "搜索启用账号")
  public ApiResult<List<PersonCandidateVO>> search(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) Integer limit) {
    PersonPickerQueryDTO query = new PersonPickerQueryDTO();
    query.setKeyword(keyword);
    query.setLimit(limit);
    return ApiResult.success(persons.search(query));
  }

  /**
   * @param userNames 逗号分隔账号，用于表单回显
   * @return 仍启用的候选；缺失项由前端标失效
   */
  @GetMapping("/resolve")
  @Operation(summary = "回显已选账号")
  public ApiResult<List<PersonCandidateVO>> resolve(
      @RequestParam(required = false) String userNames) {
    List<String> names =
        userNames == null || userNames.isBlank()
            ? List.of()
            : Arrays.stream(userNames.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    return ApiResult.success(persons.resolve(names));
  }
}
