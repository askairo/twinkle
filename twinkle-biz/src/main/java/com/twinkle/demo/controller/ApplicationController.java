package com.twinkle.demo.controller;

import com.twinkle.common.annotation.RepeatSubmit;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.demo.domain.vo.ApplicationCountVO;
import com.twinkle.demo.domain.vo.ApplicationVO;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.demo.appservice.ApplicationAppService;
import com.twinkle.demo.domain.dto.ApplicationDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Twinkle 通用申请示例；数据范围在 AppService 逐次校验。 */
@RestController
@RequestMapping("/demo/applications")
@Tag(name = "Twinkle 通用申请")
@RequiredArgsConstructor
public class ApplicationController extends BaseController {
  private final ApplicationAppService applications;

  /**
   * 获取当前用户可见申请。
   * @param personParam optional current-person filter @param todo optional personal action
   * @return 申请列表
   */
  @GetMapping
  @Operation(summary = "申请列表")
  public PageResult<java.util.List<ApplicationVO>> list(@RequestParam(required=false) java.util.List<Long> personParam,@RequestParam(required=false) String todo,@RequestParam(required=false) String status) { startPage(); return getDataTable(applications.list(personParam,todo,status)); }

  /**
   * 同列表可见范围的状态数量（忽略当前 status）。
   * @param personParam optional current-person filter
   * @param todo optional personal action
   * @return 各状态计数
   */
  @GetMapping("/tabs")
  @Operation(summary = "申请状态数量")
  public ApiResult<java.util.List<ApplicationCountVO>> tabs(@RequestParam(required=false) java.util.List<Long> personParam,@RequestParam(required=false) String todo) {
    return ApiResult.success(applications.counts(personParam, todo));
  }

  /**
   * 获取申请详情。
   * @param id 申请 ID
   * @return 申请视图
   */
  @GetMapping("/{id}")
  public ApiResult<ApplicationVO> detail(@PathVariable Long id) { return ApiResult.success("成功", applications.detail(id)); }

  /**
   * 创建本人草稿。
   * @param dto 表单
   * @return 新申请 ID
   */
  @PostMapping
  @RepeatSubmit
  public ApiResult<Long> create(@Valid @RequestBody ApplicationDTO dto) { return ApiResult.success("创建成功", applications.create(dto)); }

  /**
   * 修改本人草稿或已退回申请。
   * @param id 申请 ID
   * @param dto 表单
   * @return 结果
   */
  @PutMapping("/{id}")
  @RepeatSubmit
  public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody ApplicationDTO dto) { applications.update(id, dto); return ApiResult.success(); }

  /**
   * 删除本人未提交草稿。
   * @param id 申请 ID
   * @return 结果
   */
  @DeleteMapping("/{id}")
  @RepeatSubmit
  public ApiResult<Void> delete(@PathVariable Long id) { applications.delete(id); return ApiResult.success(); }

  /**
   * 提交申请。
   * @param id 申请 ID
   * @return 结果
   */
  @PostMapping("/{id}/submit")
  @RepeatSubmit
  public ApiResult<Void> submit(@PathVariable Long id) { applications.submit(id); return ApiResult.success(); }
}
