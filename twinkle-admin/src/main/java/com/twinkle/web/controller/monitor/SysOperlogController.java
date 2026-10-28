package com.twinkle.web.controller.monitor;



import java.io.IOException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import java.util.List;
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
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.system.domain.SysOperLog;
import com.twinkle.system.service.ISysOperLogService;

/**
 * 操作日志记录
 * 
 * @author twinkle
 */
@RestController
@RequestMapping("/monitor/operlog")
public class SysOperlogController extends BaseController
{
    @Autowired
    private ISysOperLogService operLogService;

    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    /** @param operLog 查询条件 @return 操作日志行数组与原分页元数据 */
    @GetMapping("/list")
    public PageResult<List<SysOperLog>> list(SysOperLog operLog)
    {
        startPage();
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        return getDataTable(list);
    }

    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysOperLog operLog) throws IOException
    {
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        EasyExcelUtil.export(response, "操作日志", list, SysOperLog.class);
    }

    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    /** @param operIds 日志ID集合 @return 删除结果 */
    @DeleteMapping("/{operIds}")
    public ApiResult<Void> remove(@PathVariable Long[] operIds)
    {
        return ApiResult.fromRows(operLogService.deleteOperLogByIds(operIds));
    }

    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    /** @return 原清理成功响应 */
    @DeleteMapping("/clean")
    public ApiResult<Void> clean()
    {
        operLogService.cleanOperLog();
        return ApiResult.success();
    }
}

