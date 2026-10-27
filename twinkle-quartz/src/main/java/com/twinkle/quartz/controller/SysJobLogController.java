package com.twinkle.quartz.controller;



import java.io.IOException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import java.util.List;

import com.twinkle.quartz.domain.dto.SysJobLogQuery;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.quartz.domain.SysJobLog;
import com.twinkle.quartz.service.ISysJobLogService;

/**
 * 调度日志操作处理
 * 
 * @author twinkle
 */
@RestController
@RequestMapping("/monitor/jobLog")
public class SysJobLogController extends BaseController
{
    @Autowired
    private ISysJobLogService jobLogService;

    /**
     * 查询定时任务调度日志列表。
     * @param sysJobLogQuery 查询条件 @return 调度日志行数组与原分页元数据
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:list')")
    @GetMapping("/list")
    public TableDataInfo<List<SysJobLog>> list(SysJobLogQuery sysJobLogQuery)
    {
        startPage();
        List<SysJobLog> list = jobLogService.selectJobLogList(sysJobLogQuery);
        return getDataTable(list);
    }

    /**
     * 导出定时任务调度日志列表
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:export')")
    @Log(title = "任务调度日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysJobLogQuery sysJobLogQuery) throws IOException
    {
        List<SysJobLog> list = jobLogService.selectJobLogList(sysJobLogQuery);
        EasyExcelUtil.export(response, "调度日志", list, SysJobLog.class);
    }
    
    /**
     * 根据调度编号获取详细信息。
     * @param jobLogId 调度日志ID @return 日志详情
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:query')")
    @GetMapping(value = "/{jobLogId}")
    public AjaxResultNew<SysJobLog> getInfo(@PathVariable Long jobLogId)
    {
        return AjaxResultNew.success(jobLogService.selectJobLogById(jobLogId));
    }


    /**
     * 删除定时任务调度日志。
     * @param jobLogIds 日志ID集合 @return 删除结果
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @Log(title = "定时任务调度日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{jobLogIds}")
    public AjaxResultNew<Void> remove(@PathVariable Long[] jobLogIds)
    {
        return AjaxResultNew.fromRows(jobLogService.deleteJobLogByIds(jobLogIds));
    }

    /**
     * 清空定时任务调度日志。
     * @return 原清理结果
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @Log(title = "调度日志", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    public AjaxResultNew<Void> clean()
    {
        jobLogService.cleanJobLog();
        return AjaxResultNew.success();
    }
}

