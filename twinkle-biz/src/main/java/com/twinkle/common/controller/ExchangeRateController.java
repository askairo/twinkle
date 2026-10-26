package com.twinkle.common.controller;

import java.io.UnsupportedEncodingException;
import java.util.List;

import com.twinkle.common.domain.DTO.ExchangeRateQuery;
import com.twinkle.common.domain.DTO.ExchangeRateDto;
import com.twinkle.common.domain.VO.ExchangeRateVo;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.file.FileUtils;
import com.twinkle.common.utils.poi.ExcelUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.service.IExchangeRateService;
import com.twinkle.common.core.page.TableDataInfo;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 业务汇率Controller
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@RestController
@RequestMapping("/biz/ExchangeRate")
@Tag(name ="汇率管理")
public class ExchangeRateController extends BaseController
{
    @Autowired
    private IExchangeRateService exchangeRateService;

    /**
     * 查询业务汇率列表
     */
    @GetMapping("/list")
  @Operation(summary = "", description = "根据条件查询汇率")
    public TableDataInfo<List<ExchangeRateVo>> list(ExchangeRateQuery exchangeRateQuery)
    {
        startPage();
        List<ExchangeRateVo> list = exchangeRateService.selectExchangeRateList(exchangeRateQuery);
        return getDataTable(list);
    }


    /**
     * 获取业务汇率详细信息
     */
    @GetMapping(value = "/{id}")
  @Operation(summary = "", description = "获取业务汇率详细信息")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(exchangeRateService.selectExchangeRateById(id));
    }

    /**
     * 新增业务汇率
     */
    @Log(title = "汇率管理-新增汇率", businessType = BusinessType.INSERT)
    @PostMapping
  @Operation(summary = "", description = "新增业务汇率")
    public AjaxResult add(@RequestBody ExchangeRateDto exchangeRate)
    {
        return toAjax(exchangeRateService.insertExchangeRate(exchangeRate));
    }

    /**
     * 修改业务汇率
     */
    @Log(title = "汇率管理-修改汇率", businessType = BusinessType.UPDATE)
    @PutMapping
  @Operation(summary = "", description = "修改业务汇率")
    public AjaxResult edit(@RequestBody ExchangeRateDto exchangeRate)
    {
        return toAjax(exchangeRateService.updateExchangeRate(exchangeRate));
    }

    /**
     * 删除业务汇率
     */
    @Log(title = "汇率管理-删除汇率", businessType = BusinessType.DELETE)
  @Operation(summary = "", description = "删除业务汇率")
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(exchangeRateService.deleteExchangeRateByIds(ids));
    }
    /**
     * 导出新品开发模块-计划单列表
     */
    @Log(title = "汇率列表-导出", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
  @Operation(summary = "导出")
    public void export(HttpServletResponse response,ExchangeRateQuery exchangeRateQuery)throws UnsupportedEncodingException {
        startPage();
        List<ExchangeRateVo> list = exchangeRateService.selectExchangeRateList(exchangeRateQuery);
        ExcelUtil<ExchangeRateVo> util = new ExcelUtil<ExchangeRateVo>(ExchangeRateVo.class);
        FileUtils.setAttachmentResponseHeader(response, String.format("汇率列表_%s.xlsx", DateUtils.dateTimeNow()));
        util.exportExcel(response, list, "汇率列表");
    }
}

