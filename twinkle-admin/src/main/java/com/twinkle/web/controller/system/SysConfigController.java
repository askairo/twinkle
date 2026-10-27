package com.twinkle.web.controller.system;



import java.io.IOException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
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
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.system.domain.SysConfig;
import com.twinkle.system.service.ISysConfigService;

/**
 * 参数配置 信息操作处理
 * 
 * @author twinkle
 */
@Tag(name ="参数配置")
@RestController
@RequestMapping("/system/config")
public class SysConfigController extends BaseController
{
    @Autowired
    private ISysConfigService configService;

    /**
     * 获取参数配置列表。
     * @param config 查询条件 @return 参数配置行数组与原分页元数据
     */
    @PreAuthorize("@ss.hasPermi('system:config:list')")
    @GetMapping("/list")
    public TableDataInfo<List<SysConfig>> list(SysConfig config)
    {
        startPage();
        List<SysConfig> list = configService.selectConfigList(config);
        return getDataTable(list);
    }

    @Log(title = "参数管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:config:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysConfig config) throws IOException
    {
        List<SysConfig> list = configService.selectConfigList(config);
        EasyExcelUtil.export(response, "参数数据", list, SysConfig.class);
    }

    /**
     * 根据参数编号获取详细信息。
     * @param configId 参数ID @return 参数详情
     */
    @PreAuthorize("@ss.hasPermi('system:config:query')")
    @GetMapping(value = "/{configId}")
    public AjaxResultNew<SysConfig> getInfo(@PathVariable Long configId)
    {
        return AjaxResultNew.success(configService.selectConfigById(configId));
    }

    /**
     * 根据参数键名查询参数值，保持历史值位于msg的协议。
     * @param configKey 参数键 @return 历史消息字段响应，不迁入data
     */
    @GetMapping(value = "/configKey/{configKey}")
    public AjaxResultNew<Void> getConfigKey(@PathVariable String configKey)
    {
        return AjaxResultNew.success(configService.selectConfigByKey(configKey), null);
    }

    /**
     * 新增参数配置。
     * @param config 配置资料 @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('system:config:add')")
    @Log(title = "参数管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResultNew<Void> add(@Validated @RequestBody SysConfig config)
    {
        if (!configService.checkConfigKeyUnique(config))
        {
            return AjaxResultNew.error("新增参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setCreateBy(getUsername());
        return AjaxResultNew.fromRows(configService.insertConfig(config));
    }

    /**
     * 修改参数配置。
     * @param config 配置资料 @return 更新结果
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResultNew<Void> edit(@Validated @RequestBody SysConfig config)
    {
        if (!configService.checkConfigKeyUnique(config))
        {
            return AjaxResultNew.error("修改参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setUpdateBy(getUsername());
        return AjaxResultNew.fromRows(configService.updateConfig(config));
    }

    /**
     * 删除参数配置。
     * @param configIds 参数ID集合 @return 删除结果
     */
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "参数管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{configIds}")
    public AjaxResultNew<Void> remove(@PathVariable Long[] configIds)
    {
        configService.deleteConfigByIds(configIds);
        return AjaxResultNew.success();
    }

    /**
     * 刷新参数缓存。
     * @return 原操作成功响应
     */
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "参数管理", businessType = BusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public AjaxResultNew<Void> refreshCache()
    {
        configService.resetConfigCache();
        return AjaxResultNew.success();
    }
}

