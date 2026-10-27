package com.twinkle.demo.controller;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.common.core.page.TableDataInfo;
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
  public TableDataInfo list(@RequestParam(required=false) java.util.List<Long> personParam,@RequestParam(required=false) String todo) { startPage(); return getDataTable(applications.list(personParam,todo)); }

  /**
   * 获取申请详情。
   * @param id 申请 ID
   * @return 申请视图
   */
  @GetMapping("/{id}")
  public AjaxResult detail(@PathVariable Long id) { return AjaxResult.success("成功", applications.detail(id)); }

  /**
   * 创建本人草稿。
   * @param dto 表单
   * @return 新申请 ID
   */
  @PostMapping
  public AjaxResult create(@Valid @RequestBody ApplicationDTO dto) { return AjaxResult.success("创建成功", applications.create(dto)); }

  /**
   * 修改本人草稿或已退回申请。
   * @param id 申请 ID
   * @param dto 表单
   * @return 结果
   */
  @PutMapping("/{id}")
  public AjaxResult update(@PathVariable Long id, @Valid @RequestBody ApplicationDTO dto) { applications.update(id, dto); return AjaxResult.success(); }

  /**
   * 删除本人未提交草稿。
   * @param id 申请 ID
   * @return 结果
   */
  @DeleteMapping("/{id}")
  public AjaxResult delete(@PathVariable Long id) { applications.delete(id); return AjaxResult.success(); }

  /**
   * 提交申请。
   * @param id 申请 ID
   * @return 结果
   */
  @PostMapping("/{id}/submit")
  public AjaxResult submit(@PathVariable Long id) { applications.submit(id); return AjaxResult.success(); }
}
