package com.twinkle.system.controller;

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
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.file.FileUtils;
import com.twinkle.system.domain.RequestRecord;
import com.twinkle.system.domain.dto.RequestRecordDTO;
import com.twinkle.system.domain.dto.RequestRecordQueryDTO;
import com.twinkle.system.domain.vo.RequestRecordVO;
import com.twinkle.system.domain.vo.RequestRecordDetailVO;
import com.twinkle.system.domain.vo.RequestRecordExportVO;
import com.twinkle.system.domain.assembler.RequestRecordAssembler;
import com.twinkle.system.service.IRequestRecordService;
import com.twinkle.common.utils.poi.ExcelUtil;
import com.twinkle.common.core.page.TableDataInfo;

/**
 * 请求记录Controller
 *
 * @author jackyfan
 * @date 2024-11-05
 */
@Tag(name ="请求记录")
@RestController
@RequestMapping("/system/RequestRecord")
public class RequestRecordController extends BaseController {
    @Autowired
    private IRequestRecordService requestRecordService;

    /**
     * 查询请求记录列表
     */
  @Operation(summary = "列表")
    @GetMapping("/list")
    public TableDataInfo<List<RequestRecordVO>> list(RequestRecordQueryDTO requestRecordQueryDTO)
    {
        startPage();
        List<RequestRecordVO> list = requestRecordService.list(requestRecordQueryDTO);
        return getDataTable(list);
    }

    /**
     * 导出请求记录列表
     */
  @Operation(summary = "导出")
    @Log(title = "请求记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RequestRecordQueryDTO requestRecordQueryDTO) throws UnsupportedEncodingException {
        List<RequestRecordVO> list = requestRecordService.list(requestRecordQueryDTO);
        ExcelUtil<RequestRecordExportVO> util = new ExcelUtil<RequestRecordExportVO>(RequestRecordExportVO.class);
        FileUtils.setAttachmentResponseHeader(response, String.format("请求记录数据_%s.xlsx", LocalDateTime.now()));
        util.exportExcel(response, CglibUtil.copyList(list, RequestRecordExportVO::new), "请求记录数据");
    }

    /**
     * 获取请求记录详细信息
     */
  @Operation(summary = "详情")
    @GetMapping(value = "/{id}")
    public AjaxResultNew<RequestRecord> getInfo(@PathVariable("id") Long id) {
        return AjaxResultNew.success(requestRecordService.getById(id));
    }

    /**
     * 新增请求记录
     */
  @Operation(summary = "新增")
    @Log(title = "请求记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResultNew<Integer> add(@Valid @RequestBody RequestRecordDTO requestRecordDTO) {
        RequestRecord requestRecord = RequestRecordAssembler.toEntity(requestRecordDTO);
        requestRecord.setCreateId(SecurityUtils.getUserId());
        requestRecord.setCreateBy(SecurityUtils.getUsername());
        requestRecord.setCreateName(SecurityUtils.getNickName());
        requestRecord.setCreateTime(DateUtils.getNowDate());
        return toAjaxNew(requestRecordService.save(requestRecord));
    }

    /**
     * 修改请求记录
     */
  @Operation(summary = "修改")
    @Log(title = "请求记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResultNew<Integer> edit(@Valid @RequestBody RequestRecordDTO requestRecordDTO) {
        RequestRecord requestRecord = RequestRecordAssembler.toEntity(requestRecordDTO);
        requestRecord.setUpdateId(SecurityUtils.getUserId());
        requestRecord.setUpdateBy(SecurityUtils.getUsername());
        requestRecord.setUpdateName(SecurityUtils.getNickName());
        requestRecord.setUpdateTime(DateUtils.getNowDate());
        return toAjaxNew(requestRecordService.updateById(requestRecord));
    }

    /**
     * 删除请求记录
     */
  @Operation(summary = "删除")
    @Log(title = "请求记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{id}")
    public AjaxResultNew<Integer> remove(@PathVariable("id") Long id) {
        return toAjaxNew(requestRecordService.removeById(id));
    }
}

