package com.twinkle.bizexample.controller;

import com.twinkle.bizexample.appservice.BizExampleAppService;
import com.twinkle.bizexample.appservice.BizExampleApprovalAppService;
import com.twinkle.bizexample.appservice.BizExampleCommandAppService;
import com.twinkle.bizexample.domain.dto.*;
import com.twinkle.bizexample.domain.vo.BizExampleApprovalVO;
import com.twinkle.bizexample.domain.vo.BizExampleCountVO;
import com.twinkle.bizexample.domain.vo.BizExampleVO;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.annotation.RepeatSubmit;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.enums.BusinessType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** 业务功能示例HTTP边界；所有业务编排和实体转换在AppService之后。 */
@RestController
@RequestMapping("/biz/biz-examples")
@Tag(name = "业务功能示例")
@RequiredArgsConstructor
public class BizExampleController extends BaseController {
  private final BizExampleAppService bizExamples;
  private final BizExampleCommandAppService commands;
  private final com.twinkle.bizexample.appservice.BizExampleCreationAppService creations;
  private final BizExampleApprovalAppService approvals;
  private final com.twinkle.bizexample.appservice.BizExampleExportAppService exports;

  /**
   * @param query 查询条件 @return 可见记录的真实分页
   */
  @GetMapping
  @Operation(summary = "业务功能示例分页列表")
  @PreAuthorize("@ss.hasPermi('bizExample:list')")
  public PageResult<List<BizExampleVO>> list(@Valid BizExampleQueryDTO query) {
    startPage();
    return getDataTable(bizExamples.list(query));
  }

  /**
   * @param query 当前已应用筛选，忽略当前页；身份和数据范围由服务器绑定
   * @return 异步报表任务ID，完成后在导出中心获取授权下载链接
   */
  @PostMapping("/export")
  @Operation(summary = "业务功能示例异步导出")
  @PreAuthorize("@ss.hasPermi('bizExample:list') and @ss.hasPermi('bizExample:query')")
  @Log(
      title = "业务功能示例导出",
      businessType = BusinessType.EXPORT,
      isSaveRequestData = false,
      isSaveResponseData = false)
  public ApiResult<String> export(@Valid BizExampleQueryDTO query) {
    return ApiResult.success("导出任务已创建", exports.export(query));
  }

  /**
   * @param query 同列表过滤 @return 全部状态计数
   */
  @GetMapping("/tabs")
  @Operation(summary = "业务单据状态数量")
  @PreAuthorize("@ss.hasPermi('bizExample:list')")
  public ApiResult<List<BizExampleCountVO>> counts(@Valid BizExampleQueryDTO query) {
    return ApiResult.success(bizExamples.counts(query));
  }

  /**
   * @param id 供应商ID @return 完整主从资料
   */
  @GetMapping("/{id}")
  @Operation(summary = "业务功能示例详情")
  @PreAuthorize("@ss.hasPermi('bizExample:query')")
  public ApiResult<BizExampleVO> detail(@PathVariable Long id) {
    return ApiResult.success(bizExamples.detail(id));
  }

  /**
   * @param dto 完整资料 @param submit 是否保存并提交 @return 新资料ID
   */
  @PostMapping
  @Operation(summary = "保存业务单据草稿")
  @PreAuthorize("@ss.hasPermi('bizExample:add')")
  @Log(
      title = "业务功能示例",
      businessType = BusinessType.INSERT,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<String> create(
      @Valid @RequestBody BizExampleDTO dto, @RequestParam(defaultValue = "false") boolean submit) {
    return ApiResult.success(submit ? "已提交审批" : "草稿已保存", creations.create(dto, submit));
  }

  /**
   * @param id 供应商ID @param dto 资料与版本 @param submit 是否保存并提交 @return 保存结果
   */
  @PutMapping("/{id}")
  @Operation(summary = "更新本人可编辑资料")
  @PreAuthorize("@ss.hasPermi('bizExample:edit')")
  @Log(
      title = "业务功能示例",
      businessType = BusinessType.UPDATE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> update(
      @PathVariable Long id,
      @Valid @RequestBody BizExampleDTO dto,
      @RequestParam(defaultValue = "false") boolean submit) {
    commands.update(id, dto, submit);
    return ApiResult.success();
  }

  /**
   * @param id 供应商ID @return 提交结果
   */
  @PostMapping("/{id}/submit")
  @PreAuthorize("@ss.hasPermi('bizExample:submit')")
  @Log(
      title = "业务功能示例提交",
      businessType = BusinessType.UPDATE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> submit(@PathVariable Long id) {
    bizExamples.submit(id);
    return ApiResult.success();
  }

  /**
   * @param id 供应商ID @return 真实流程快照
   */
  @GetMapping("/{id}/approval")
  @PreAuthorize("@ss.hasPermi('bizExample:query')")
  public ApiResult<BizExampleApprovalVO> approval(@PathVariable Long id) {
    return ApiResult.success(approvals.read(id));
  }

  /**
   * @param id 供应商ID @param dto 审批白名单 @return 办理结果
   */
  @PostMapping("/{id}/approval")
  @PreAuthorize("@ss.hasPermi('bizExample:approve')")
  @Log(
      title = "供应商审批",
      businessType = BusinessType.APPROVE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> approve(
      @PathVariable Long id, @Valid @RequestBody BizExampleApprovalDTO dto) {
    approvals.approve(id, dto);
    return ApiResult.success();
  }

  /**
   * @param id 本人未提交草稿 @return 删除结果
   */
  @DeleteMapping("/{id}")
  @Operation(summary = "删除未提交草稿")
  @PreAuthorize("@ss.hasPermi('bizExample:remove')")
  @Log(
      title = "业务单据草稿",
      businessType = BusinessType.DELETE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> delete(@PathVariable Long id) {
    bizExamples.delete(id);
    return ApiResult.success();
  }

  /**
   * @param name 名称 @param id 当前供应商或null @return 同名提示，不返回冲突记录详情
   */
  @GetMapping("/duplicate-name")
  @Operation(summary = "供应商同名提示")
  @PreAuthorize("@ss.hasPermi('bizExample:query')")
  public ApiResult<Boolean> duplicateName(
      @RequestParam String name, @RequestParam(required = false) Long id) {
    return ApiResult.success(bizExamples.duplicateName(id, name));
  }
}
