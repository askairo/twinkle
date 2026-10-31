package com.twinkle.common.controller;

import com.twinkle.common.annotation.Log;
import com.twinkle.common.appservice.CommonAttachmentHttpAppService;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.DTO.CommonAttachmentDTO;
import com.twinkle.common.domain.DTO.CommonAttachmentQueryDTO;
import com.twinkle.common.domain.VO.BizCommonAttachmentExportVO;
import com.twinkle.common.domain.VO.CommonAttachmentVO;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import com.twinkle.common.utils.file.FileUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 旧通用附件HTTP；受保护业务附件不能由此旁路读取或修改。 */
@RestController
@RequestMapping("/common/attachment")
@Tag(name = "业务通用附件")
@RequiredArgsConstructor
public class CommonAttachmentController extends BaseController {
  private final CommonAttachmentHttpAppService attachments;

  /**
   * @param query 查询边界 @return 排除受保护模型后的真实分页
   */
  @GetMapping("/list")
  @Operation(summary = "列表")
  @Log(title = "业务通用附件-列表", businessType = BusinessType.QUERY, isSaveResponseData = false)
  public PageResult<List<CommonAttachmentVO>> list(CommonAttachmentQueryDTO query) {
    startPage();
    return getDataTable(attachments.list(query));
  }

  /**
   * @param response 下载响应 @param query 查询边界 @throws UnsupportedEncodingException 响应编码失败
   */
  @PostMapping("/export")
  @Operation(summary = "导出")
  @Log(
      title = "业务通用附件",
      businessType = BusinessType.EXPORT,
      isSaveRequestData = false,
      isSaveResponseData = false)
  public void export(HttpServletResponse response, CommonAttachmentQueryDTO query)
      throws IOException {
    FileUtils.setAttachmentResponseHeader(response, "业务通用附件.xlsx");
    EasyExcelUtil.export(
        response, "业务通用附件数据", attachments.export(query), BizCommonAttachmentExportVO.class);
  }

  /**
   * @param id 关系ID @return 非受保护模型关系
   */
  @GetMapping("/{id}")
  @Operation(summary = "详情")
  public ApiResult<CommonAttachment> detail(@PathVariable Long id) {
    return ApiResult.success(attachments.detail(id));
  }

  /**
   * @param dto 旧表单 @return 写入结果
   */
  @PostMapping
  @Operation(summary = "新增")
  @Log(
      title = "业务通用附件",
      businessType = BusinessType.INSERT,
      isSaveRequestData = false,
      isSaveResponseData = false)
  public ApiResult<Void> add(@Valid @RequestBody CommonAttachmentDTO dto) {
    return toAjax(attachments.add(dto));
  }

  /**
   * @param dto 旧表单和关系ID @return 写入结果
   */
  @PutMapping
  @Operation(summary = "修改")
  @Log(
      title = "业务通用附件",
      businessType = BusinessType.UPDATE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  public ApiResult<Void> edit(@Valid @RequestBody CommonAttachmentDTO dto) {
    return toAjax(attachments.edit(dto));
  }

  /**
   * @param id 关系ID @return 删除结果
   */
  @DeleteMapping("/{id}")
  @Operation(summary = "删除")
  @Log(
      title = "业务通用附件",
      businessType = BusinessType.DELETE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  public ApiResult<Void> remove(@PathVariable Long id) {
    return toAjax(attachments.remove(id));
  }
}
