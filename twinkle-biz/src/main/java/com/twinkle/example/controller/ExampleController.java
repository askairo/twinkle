package com.twinkle.example.controller;

import com.twinkle.common.annotation.Log;
import com.twinkle.common.annotation.RepeatSubmit;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.example.appservice.ExampleAppService;
import com.twinkle.example.appservice.ExampleApprovalAppService;
import com.twinkle.example.appservice.ExampleCommandAppService;
import com.twinkle.example.appservice.ExampleCreationAppService;
import com.twinkle.example.appservice.ExampleQueryAppService;
import com.twinkle.example.domain.dto.*;
import com.twinkle.example.domain.vo.ExampleApprovalVO;
import com.twinkle.example.domain.vo.ExampleCountVO;
import com.twinkle.example.domain.vo.ExampleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 业务功能示例HTTP边界；所有业务编排和实体转换在AppService之后。 */
@RestController
@RequestMapping("/examples")
@Tag(name = "业务功能示例")
@RequiredArgsConstructor
public class ExampleController extends BaseController {
  private final ExampleQueryAppService queries;
  private final ExampleAppService examples;
  private final ExampleCommandAppService commands;
  private final ExampleCreationAppService creations;
  private final ExampleApprovalAppService approvals;
  private final com.twinkle.example.appservice.ExampleExportAppService exports;

  /**
   * @param query 查询条件 @return 可见记录的真实分页
   */
  @GetMapping
  @Operation(summary = "业务功能示例分页列表")
  public PageResult<List<ExampleVO>> list(@Valid ExampleQueryDTO query) {
    startPage();
    return getDataTable(queries.list(query));
  }

  /**
   * @param query 当前已应用筛选，忽略当前页；身份和数据范围由服务器绑定
   * @return 异步报表任务ID，完成后在导出中心获取授权下载链接
   */
  @PostMapping("/export")
  @Operation(summary = "业务功能示例异步导出")
  @Log(
      title = "业务功能示例导出",
      businessType = BusinessType.EXPORT,
      isSaveRequestData = false,
      isSaveResponseData = false)
  public ApiResult<String> export(@Valid ExampleQueryDTO query) {
    return ApiResult.success("导出任务已创建", exports.export(query));
  }

  /**
   * @param query 同列表过滤 @return 全部状态计数
   */
  @GetMapping("/tabs")
  @Operation(summary = "业务单据状态数量")
  public ApiResult<List<ExampleCountVO>> counts(@Valid ExampleQueryDTO query) {
    return ApiResult.success(queries.counts(query));
  }

  /**
   * @param id 供应商ID @return 完整主从资料
   */
  @GetMapping("/{id}")
  @Operation(summary = "业务功能示例详情")
  public ApiResult<ExampleVO> detail(@PathVariable Long id) {
    return ApiResult.success(queries.detail(id));
  }

  /**
   * @param dto 完整资料 @param submit 是否保存并提交 @return 新资料ID
   */
  @PostMapping
  @Operation(summary = "保存业务单据草稿")
  @Log(
      title = "业务功能示例",
      businessType = BusinessType.INSERT,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<String> create(
      @Valid @RequestBody ExampleDTO dto, @RequestParam(defaultValue = "false") boolean submit) {
    return ApiResult.success(submit ? "已提交审批" : "草稿已保存", creations.create(dto, submit));
  }

  /**
   * @param id 供应商ID @param dto 资料与版本 @param submit 是否保存并提交 @return 保存结果
   */
  @PutMapping("/{id}")
  @Operation(summary = "更新本人可编辑资料")
  @Log(
      title = "业务功能示例",
      businessType = BusinessType.UPDATE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> update(
      @PathVariable Long id,
      @Valid @RequestBody ExampleDTO dto,
      @RequestParam(defaultValue = "false") boolean submit) {
    commands.update(id, dto, submit);
    return ApiResult.success();
  }

  /**
   * @param id 供应商ID @return 提交结果
   */
  @PostMapping("/{id}/submit")
  @Log(
      title = "业务功能示例提交",
      businessType = BusinessType.UPDATE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> submit(@PathVariable Long id) {
    examples.submit(id);
    return ApiResult.success();
  }

  /**
   * @param id 供应商ID @return 真实流程快照
   */
  @GetMapping("/{id}/approval")
  public ApiResult<ExampleApprovalVO> approval(@PathVariable Long id) {
    return ApiResult.success(approvals.read(id));
  }

  /**
   * @param id 供应商ID @param dto 审批白名单 @return 办理结果
   */
  @PostMapping("/{id}/approval")
  @Log(
      title = "供应商审批",
      businessType = BusinessType.APPROVE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> approve(
      @PathVariable Long id, @Valid @RequestBody ExampleApprovalDTO dto) {
    approvals.approve(id, dto);
    return ApiResult.success();
  }

  /**
   * @param id 本人未提交草稿 @return 删除结果
   */
  @DeleteMapping("/{id}")
  @Operation(summary = "删除未提交草稿")
  @Log(
      title = "业务单据草稿",
      businessType = BusinessType.DELETE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> delete(@PathVariable Long id) {
    examples.delete(id);
    return ApiResult.success();
  }

  /**
   * @param name 名称 @param id 当前供应商或null @return 同名提示，不返回冲突记录详情
   */
  @GetMapping("/duplicate-name")
  @Operation(summary = "供应商同名提示")
  public ApiResult<Boolean> duplicateName(
      @RequestParam String name, @RequestParam(required = false) Long id) {
    return ApiResult.success(queries.duplicateName(id, name));
  }
}
