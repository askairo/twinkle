package com.twinkle.system.controller;



import java.io.IOException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import cn.hutool.extra.cglib.CglibUtil;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.file.FileUtils;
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

import java.time.LocalDateTime;
import java.util.List;

/**
 * 描述: 邮件发送记录Controller
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Tag(name ="邮件发送记录")
@RestController
@RequestMapping("/system/email-record")
public class EmailSendRecordController extends BaseController {
  @Autowired private IEmailSendRecordService emailSendRecordService;

@Operation(summary = "列表")
  @PostMapping("/list")
  public PageResult<List<EmailSendRecordVO>> list(
      @Valid @RequestBody EmailSendRecordQueryDTO emailSendRecordQueryDTO) {
    startPage();
    List<EmailSendRecordVO> list = emailSendRecordService.list(emailSendRecordQueryDTO);
    return getDataTable(list);
  }

@Operation(summary = "导出")
  @Log(title = "邮件发送记录", businessType = BusinessType.EXPORT)
  @PostMapping("/export")
  public void export(HttpServletResponse response, EmailSendRecordQueryDTO emailSendRecordQueryDTO)
      throws IOException {
    List<EmailSendRecordVO> list = emailSendRecordService.list(emailSendRecordQueryDTO);
    EasyExcelUtil.export(response, "邮件发送记录数据", CglibUtil.copyList(list, EmailSendRecordExportVO::new), EmailSendRecordExportVO.class);
  }

@Operation(summary = "详情")
  @GetMapping(value = "/{id}")
  public ApiResult<EmailSendRecord> getInfo(@PathVariable("id") Long id) {
    return ApiResult.success(emailSendRecordService.getById(id));
  }

@Operation(summary = "失败信息")
  @GetMapping("/error-msg")
  public ApiResult<List<String>> errorMsgList(
      @RequestParam("bizId") Long bizId, @RequestParam("bizModel") String bizModel) {
    return ApiResult.success(emailSendRecordService.errorMsgList(bizId, bizModel));
  }

@Operation(summary = "发送记录——业务相关")
  @GetMapping("/{bizModel}/{bizId}")
  public ApiResult<List<EmailSendRecordVO>> list(
      @PathVariable("bizModel") String bizModel,
      @PathVariable("bizId") Long bizId,
      @RequestParam("status") Integer status) {
    return ApiResult.success(
        emailSendRecordService.list(
            EmailSendRecordQueryDTO.builder()
                .bizId(bizId)
                .bizModel(bizModel)
                .status(status)
                .build()));
  }
}

