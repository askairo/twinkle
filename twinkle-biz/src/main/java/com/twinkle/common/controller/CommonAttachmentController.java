package com.twinkle.common.controller;

import cn.hutool.extra.cglib.CglibUtil;
import java.io.UnsupportedEncodingException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.AutoFillUtil;
import com.twinkle.common.utils.file.FileUtils;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.DTO.CommonAttachmentDTO;
import com.twinkle.common.domain.DTO.CommonAttachmentQueryDTO;
import com.twinkle.common.domain.VO.CommonAttachmentVO;
import com.twinkle.common.domain.VO.BizCommonAttachmentDetailVO;
import com.twinkle.common.domain.VO.BizCommonAttachmentExportVO;
import com.twinkle.common.service.ICommonAttachmentService;
import com.twinkle.common.utils.poi.ExcelUtil;
import com.twinkle.common.core.page.TableDataInfo;

/**
 * 描述: 业务通用附件Controller
 *
 * <p>创建日期: 2025-06-07
 *
 * @author xukangcong
 */
@Tag(name ="业务通用附件")
@RestController
@RequestMapping("/common/attachment")
public class CommonAttachmentController extends BaseController {
  @Autowired private ICommonAttachmentService bizCommonAttachmentService;

@Operation(summary = "列表")
  @Log(title = "业务通用附件-列表", businessType = BusinessType.QUERY, isSaveResponseData = false)
@GetMapping("/list")
  public TableDataInfo<List<CommonAttachmentVO>> list(CommonAttachmentQueryDTO commonAttachmentQueryDTO) {
    startPage();
    List<CommonAttachmentVO> list = bizCommonAttachmentService.list(commonAttachmentQueryDTO);
    return getDataTable(list);
  }

@Operation(summary = "导出")
  @Log(title = "业务通用附件", businessType = BusinessType.EXPORT)
  @PostMapping("/export")
  public void export(HttpServletResponse response, CommonAttachmentQueryDTO commonAttachmentQueryDTO) throws UnsupportedEncodingException {
    List<CommonAttachmentVO> list = bizCommonAttachmentService.list(commonAttachmentQueryDTO);
    ExcelUtil<BizCommonAttachmentExportVO> util = new ExcelUtil<BizCommonAttachmentExportVO>(BizCommonAttachmentExportVO.class);
    FileUtils.setAttachmentResponseHeader(response, String.format("业务通用附件数据_%s.xlsx", LocalDateTime.now()));
    util.exportExcel(response, CglibUtil.copyList(list, BizCommonAttachmentExportVO::new), "业务通用附件数据");
  }

@Operation(summary = "详情")
  @GetMapping(value = "/{id}")
  public AjaxResultNew<CommonAttachment> getInfo(@PathVariable("id") Long id) {
    return AjaxResultNew.success(bizCommonAttachmentService.getById(id));
  }

@Operation(summary = "新增")
  @Log(title = "业务通用附件", businessType = BusinessType.INSERT)
  @PostMapping
  public AjaxResultNew<Integer> add(@Valid @RequestBody CommonAttachmentDTO commonAttachmentDTO) {
    CommonAttachment bizCommonAttachment = commonAttachmentDTO.toEntity();
    AutoFillUtil.autoFill(bizCommonAttachment, BusinessType.INSERT);
    return toAjaxNew(bizCommonAttachmentService.save(bizCommonAttachment));
  }

@Operation(summary = "修改")
  @Log(title = "业务通用附件", businessType = BusinessType.UPDATE)
  @PutMapping
  public AjaxResultNew<Integer> edit(@Valid @RequestBody CommonAttachmentDTO commonAttachmentDTO) {
    CommonAttachment bizCommonAttachment = commonAttachmentDTO.toEntity();
    AutoFillUtil.autoFill(bizCommonAttachment, BusinessType.UPDATE);
    return toAjaxNew(bizCommonAttachmentService.updateById(bizCommonAttachment));
  }

@Operation(summary = "删除")
  @Log(title = "业务通用附件", businessType = BusinessType.DELETE)
  @DeleteMapping("/{id}")
  public AjaxResultNew<Integer> remove(@PathVariable("id") Long id) {
    return toAjaxNew(bizCommonAttachmentService.removeById(id));
  }
}

