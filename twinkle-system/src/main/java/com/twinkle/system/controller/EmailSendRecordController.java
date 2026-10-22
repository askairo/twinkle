package com.twinkle.system.controller;

import cn.hutool.extra.cglib.CglibUtil;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.file.FileUtils;
import com.twinkle.common.utils.poi.ExcelUtil;
import com.twinkle.system.domain.EmailSendRecord;
import com.twinkle.system.domain.dto.EmailSendRecordQueryDTO;
import com.twinkle.system.domain.vo.EmailSendRecordExportVO;
import com.twinkle.system.domain.vo.EmailSendRecordVO;
import com.twinkle.system.service.IEmailSendRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 描述: 邮件发送记录Controller
 *
 * <p>创建日期: 2025-07-09
 *
 * @author dingsheng
 */
@Tag(name ="邮件发送记录")
@RestController
@RequestMapping("/system/email-record")
public class EmailSendRecordController extends BaseController {
  @Autowired private IEmailSendRecordService emailSendRecordService;

@Operation(summary = "列表")
  @PostMapping("/list")
  public TableDataInfo<List<EmailSendRecordVO>> list(
      @Valid @RequestBody EmailSendRecordQueryDTO emailSendRecordQueryDTO) {
    startPage();
    List<EmailSendRecordVO> list = emailSendRecordService.list(emailSendRecordQueryDTO);
    return getDataTable(list);
  }

@Operation(summary = "导出")
  @Log(title = "邮件发送记录", businessType = BusinessType.EXPORT)
  @PostMapping("/export")
  public void export(HttpServletResponse response, EmailSendRecordQueryDTO emailSendRecordQueryDTO)
      throws UnsupportedEncodingException {
    List<EmailSendRecordVO> list = emailSendRecordService.list(emailSendRecordQueryDTO);
    ExcelUtil<EmailSendRecordExportVO> util =
        new ExcelUtil<EmailSendRecordExportVO>(EmailSendRecordExportVO.class);
    FileUtils.setAttachmentResponseHeader(
        response, String.format("邮件发送记录数据_%s.xlsx", LocalDateTime.now()));
    util.exportExcel(response, CglibUtil.copyList(list, EmailSendRecordExportVO::new), "邮件发送记录数据");
  }

@Operation(summary = "详情")
  @GetMapping(value = "/{id}")
  public AjaxResultNew<EmailSendRecord> getInfo(@PathVariable("id") Long id) {
    return AjaxResultNew.success(emailSendRecordService.getById(id));
  }

@Operation(summary = "失败信息")
  @GetMapping("/error-msg")
  public AjaxResultNew<List<String>> errorMsgList(
      @RequestParam("bizId") Long bizId, @RequestParam("bizModel") String bizModel) {
    return AjaxResultNew.success(emailSendRecordService.errorMsgList(bizId, bizModel));
  }

@Operation(summary = "发送记录——业务相关")
  @GetMapping("/{bizModel}/{bizId}")
  public AjaxResultNew<List<EmailSendRecordVO>> list(
      @PathVariable("bizModel") String bizModel,
      @PathVariable("bizId") Long bizId,
      @RequestParam("status") Integer status) {
    return AjaxResultNew.success(
        emailSendRecordService.list(
            EmailSendRecordQueryDTO.builder()
                .bizId(bizId)
                .bizModel(bizModel)
                .status(status)
                .build()));
  }
}

