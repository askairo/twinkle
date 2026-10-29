package com.twinkle.supplier.controller;

import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.annotation.RepeatSubmit;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.supplier.domain.vo.SupplierVO;
import com.twinkle.supplier.domain.vo.SupplierCountVO;
import com.twinkle.supplier.domain.vo.SupplierApprovalVO;
import java.util.List;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.supplier.appservice.SupplierAppService;
import com.twinkle.supplier.appservice.SupplierCommandAppService;
import com.twinkle.supplier.appservice.SupplierApprovalAppService;
import com.twinkle.supplier.domain.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** 供应商HTTP边界；所有业务编排和实体转换在AppService之后。 */
@RestController
@RequestMapping("/biz/suppliers")
@Tag(name = "供应商准入")
@RequiredArgsConstructor
public class SupplierController extends BaseController {
  private final SupplierAppService suppliers;
  private final SupplierCommandAppService commands;
  private final com.twinkle.supplier.appservice.SupplierCreationAppService creations;
  private final SupplierApprovalAppService approvals;
  private final com.twinkle.supplier.appservice.SupplierExportAppService exports;

  /** @param query 查询条件 @return 可见记录的真实分页 */
  @GetMapping @Operation(summary = "供应商分页列表")
  @PreAuthorize("@ss.hasPermi('supplier:list')")
  public PageResult<List<SupplierVO>> list(@Valid SupplierQueryDTO query) { startPage(); return getDataTable(suppliers.list(query)); }

  /**
   * @param query 当前已应用筛选，忽略当前页；身份和数据范围由服务器绑定
   * @return 异步报表任务ID，完成后在导出中心获取授权下载链接
   */
  @PostMapping("/export") @Operation(summary="供应商异步导出")
  @PreAuthorize("@ss.hasPermi('supplier:list') and @ss.hasPermi('supplier:query')")
  @Log(title="供应商导出",businessType=BusinessType.EXPORT,isSaveRequestData=false,isSaveResponseData=false)
  public ApiResult<String> export(@Valid SupplierQueryDTO query) {return ApiResult.success("导出任务已创建",exports.export(query));}

  /** @param query 同列表过滤 @return 全部状态计数 */
  @GetMapping("/tabs") @Operation(summary = "供应商状态数量")
  @PreAuthorize("@ss.hasPermi('supplier:list')")
  public ApiResult<List<SupplierCountVO>> counts(@Valid SupplierQueryDTO query) { return ApiResult.success(suppliers.counts(query)); }

  /** @param id 供应商ID @return 完整主从资料 */
  @GetMapping("/{id}") @Operation(summary = "供应商详情")
  @PreAuthorize("@ss.hasPermi('supplier:query')")
  public ApiResult<SupplierVO> detail(@PathVariable Long id) { return ApiResult.success(suppliers.detail(id)); }

  /** @param dto 完整资料 @param submit 是否保存并提交 @return 新资料ID */
  @PostMapping @Operation(summary = "保存供应商草稿")
  @PreAuthorize("@ss.hasPermi('supplier:add')")
  @Log(title="供应商准入",businessType=BusinessType.INSERT,isSaveRequestData=false,isSaveResponseData=false)
  @RepeatSubmit
  public ApiResult<String> create(@Valid @RequestBody SupplierDTO dto, @RequestParam(defaultValue="false") boolean submit) {
    return ApiResult.success(submit ? "已提交审批" : "草稿已保存", creations.create(dto,submit));
  }

  /** @param id 供应商ID @param dto 资料与版本 @param submit 是否保存并提交 @return 保存结果 */
  @PutMapping("/{id}") @Operation(summary = "更新本人可编辑资料")
  @PreAuthorize("@ss.hasPermi('supplier:edit')")
  @Log(title="供应商准入",businessType=BusinessType.UPDATE,isSaveRequestData=false,isSaveResponseData=false)
  @RepeatSubmit
  public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody SupplierDTO dto, @RequestParam(defaultValue="false") boolean submit) {
    commands.update(id,dto,submit); return ApiResult.success();
  }

  /** @param id 供应商ID @return 提交结果 */
  @PostMapping("/{id}/submit") @PreAuthorize("@ss.hasPermi('supplier:submit')")
  @Log(title="供应商提交",businessType=BusinessType.UPDATE,isSaveRequestData=false,isSaveResponseData=false)
  @RepeatSubmit
  public ApiResult<Void> submit(@PathVariable Long id) { suppliers.submit(id); return ApiResult.success(); }

  /** @param id 供应商ID @return 真实流程快照 */
  @GetMapping("/{id}/approval") @PreAuthorize("@ss.hasPermi('supplier:query')")
  public ApiResult<SupplierApprovalVO> approval(@PathVariable Long id) { return ApiResult.success(approvals.read(id)); }

  /** @param id 供应商ID @param dto 审批白名单 @return 办理结果 */
  @PostMapping("/{id}/approval") @PreAuthorize("@ss.hasPermi('supplier:approve')")
  @Log(title="供应商审批",businessType=BusinessType.APPROVE,isSaveRequestData=false,isSaveResponseData=false)
  @RepeatSubmit
  public ApiResult<Void> approve(@PathVariable Long id,@Valid @RequestBody SupplierApprovalDTO dto) { approvals.approve(id,dto); return ApiResult.success(); }

  /** @param id 本人未提交草稿 @return 删除结果 */
  @DeleteMapping("/{id}") @Operation(summary = "删除未提交草稿")
  @PreAuthorize("@ss.hasPermi('supplier:remove')")
  @Log(title="供应商草稿",businessType=BusinessType.DELETE,isSaveRequestData=false,isSaveResponseData=false)
  @RepeatSubmit
  public ApiResult<Void> delete(@PathVariable Long id) { suppliers.delete(id); return ApiResult.success(); }

  /** @param name 名称 @param id 当前供应商或null @return 同名提示，不返回冲突记录详情 */
  @GetMapping("/duplicate-name") @Operation(summary = "供应商同名提示")
  @PreAuthorize("@ss.hasPermi('supplier:query')")
  public ApiResult<Boolean> duplicateName(@RequestParam String name, @RequestParam(required = false) Long id) {
    return ApiResult.success(suppliers.duplicateName(id, name));
  }
}
