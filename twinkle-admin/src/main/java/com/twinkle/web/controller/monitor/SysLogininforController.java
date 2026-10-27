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
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.framework.web.service.SysPasswordService;
import com.twinkle.system.domain.SysLogininfor;
import com.twinkle.system.service.ISysLogininforService;

/**
 * 系统访问记录
 * 
 * @author twinkle
 */
@RestController
@RequestMapping("/monitor/logininfor")
public class SysLogininforController extends BaseController
{
    @Autowired
    private ISysLogininforService logininforService;

    @Autowired
    private SysPasswordService passwordService;

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    /** @param logininfor 查询条件 @return 登录日志行数组与原分页元数据 */
    @GetMapping("/list")
    public TableDataInfo<List<SysLogininfor>> list(SysLogininfor logininfor)
    {
        startPage();
        List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
        return getDataTable(list);
    }

    @Log(title = "登录日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysLogininfor logininfor) throws IOException
    {
        List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
        EasyExcelUtil.export(response, "登录日志", list, SysLogininfor.class);
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    /** @param infoIds 日志ID集合 @return 删除结果 */
    @DeleteMapping("/{infoIds}")
    public AjaxResultNew<Void> remove(@PathVariable Long[] infoIds)
    {
        return AjaxResultNew.fromRows(logininforService.deleteLogininforByIds(infoIds));
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @Log(title = "登录日志", businessType = BusinessType.CLEAN)
    /** @return 清理结果 */
    @DeleteMapping("/clean")
    public AjaxResultNew<Void> clean()
    {
        logininforService.cleanLogininfor();
        return AjaxResultNew.success();
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:unlock')")
    @Log(title = "账户解锁", businessType = BusinessType.OTHER)
    /** @param userName 目标账号 @return 原解锁结果 */
    @GetMapping("/unlock/{userName}")
    public AjaxResultNew<Void> unlock(@PathVariable("userName") String userName)
    {
        passwordService.clearLoginRecordCache(userName);
        return AjaxResultNew.success();
    }
}

