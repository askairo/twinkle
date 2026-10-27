package com.twinkle.web.controller.system;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import com.twinkle.system.domain.SysNotice;
import com.twinkle.system.service.ISysNoticeService;

/**
 * 公告 信息操作处理
 * 
 * @author twinkle
 */
@Tag(name ="公告")
@RestController
@RequestMapping("/system/notice")
public class SysNoticeController extends BaseController
{
    @Autowired
    private ISysNoticeService noticeService;

    /**
     * 获取通知公告列表。
     * @param notice 查询条件 @return 公告行数组与原分页元数据
     */
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @GetMapping("/list")
    public TableDataInfo<List<SysNotice>> list(SysNotice notice)
    {
        startPage();
        List<SysNotice> list = noticeService.selectNoticeList(notice);
        return getDataTable(list);
    }

    /**
     * 根据通知公告编号获取详细信息。
     * @param noticeId 公告ID @return 公告详情
     */
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @GetMapping(value = "/{noticeId}")
    public AjaxResultNew<SysNotice> getInfo(@PathVariable Long noticeId)
    {
        return AjaxResultNew.success(noticeService.selectNoticeById(noticeId));
    }

    /**
     * 新增通知公告。
     * @param notice 公告内容 @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResultNew<Void> add(@Validated @RequestBody SysNotice notice)
    {
        notice.setCreateBy(getUsername());
        return AjaxResultNew.fromRows(noticeService.insertNotice(notice));
    }

    /**
     * 修改通知公告。
     * @param notice 公告内容 @return 更新结果
     */
    @PreAuthorize("@ss.hasPermi('system:notice:edit')")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResultNew<Void> edit(@Validated @RequestBody SysNotice notice)
    {
        notice.setUpdateBy(getUsername());
        return AjaxResultNew.fromRows(noticeService.updateNotice(notice));
    }

    /**
     * 删除通知公告。
     * @param noticeIds 公告ID集合 @return 删除结果
     */
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @DeleteMapping("/{noticeIds}")
    public AjaxResultNew<Void> remove(@PathVariable Long[] noticeIds)
    {
        return AjaxResultNew.fromRows(noticeService.deleteNoticeByIds(noticeIds));
    }
}

