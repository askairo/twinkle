package com.twinkle.web.controller.system;



import java.io.IOException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.domain.entity.SysDictData;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.system.service.ISysDictDataService;
import com.twinkle.system.service.ISysDictTypeService;

/**
 * 数据字典信息
 * 
 * @author twinkle
 */
@Tag(name ="数据字典")
@RestController
@RequestMapping("/system/dict/data")
public class SysDictDataController extends BaseController
{
    @Autowired
    private ISysDictDataService dictDataService;

    @Autowired
    private ISysDictTypeService dictTypeService;

    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    /** @param dictData 查询条件 @return 字典条目行数组与原分页元数据 */
    @GetMapping("/list")
    public PageResult<List<SysDictData>> list(SysDictData dictData)
    {
        startPage();
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        return getDataTable(list);
    }

    @Log(title = "字典数据", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysDictData dictData) throws IOException
    {
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        EasyExcelUtil.export(response, "字典数据", list, SysDictData.class);
    }

    /**
     * 查询字典数据详细。
     * @param dictCode 字典数据ID @return 字典数据详情
     */
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = "/{dictCode}")
    public ApiResult<SysDictData> getInfo(@PathVariable Long dictCode)
    {
        return ApiResult.success(dictDataService.selectDictDataById(dictCode));
    }

    /**
     * 根据字典类型查询字典数据信息。
     * @param dictType 字典类型 @return 字典条目，空来源仍返回空数组
     */
    @GetMapping(value = "/type/{dictType}")
    public ApiResult<List<SysDictData>> dictType(@PathVariable("dictType") String dictType)
    {
        List<SysDictData> data = dictTypeService.selectDictDataByType(dictType);
        if (StringUtils.isNull(data))
        {
            data = new ArrayList<SysDictData>();
        }
        return ApiResult.success(data);
    }

    /**
     * 新增字典数据。
     * @param dict 字典数据 @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @PostMapping
    public ApiResult<Void> add(@Validated @RequestBody SysDictData dict)
    {
        dict.setCreateBy(getUsername());
        return ApiResult.fromRows(dictDataService.insertDictData(dict));
    }

    /**
     * 修改保存字典数据。
     * @param dict 字典数据 @return 更新结果
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public ApiResult<Void> edit(@Validated @RequestBody SysDictData dict)
    {
        dict.setUpdateBy(getUsername());
        return ApiResult.fromRows(dictDataService.updateDictData(dict));
    }

    /**
     * 删除字典数据。
     * @param dictCodes 字典数据ID集合 @return 删除结果
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @Log(title = "字典类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dictCodes}")
    public ApiResult<Void> remove(@PathVariable Long[] dictCodes)
    {
        dictDataService.deleteDictDataByIds(dictCodes);
        return ApiResult.success();
    }
}

