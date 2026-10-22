package com.twinkle.common.utils;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.page.PageDomain;
import com.twinkle.common.core.page.TableSupport;
import com.twinkle.common.utils.sql.SqlUtil;
import java.util.List;
import org.springframework.beans.BeanUtils;

/**
 * 分页工具类
 * 
 * @author twinkle
 */
public class PageUtils extends PageHelper
{
    /**
     * 设置请求分页数据
     */
    public static void startPage()
    {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
        Boolean reasonable = pageDomain.getReasonable();
        PageHelper.startPage(pageNum, pageSize, orderBy).setReasonable(reasonable);
    }

    /**
     * 设置请求分页数据
     */
    public static void startPage(Integer pageSize)
    {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
        Boolean reasonable = pageDomain.getReasonable();
        PageHelper.startPage(pageNum, pageSize, orderBy).setReasonable(reasonable);
    }

    /**
     * 清理分页的线程变量
     */
    public static void clearPage()
    {
        PageHelper.clearPage();
    }

    /**
     * 转化分页对象，并保留原始的分页元数据（如总条数、当前页码、页大小等）。
     *
     * <p>当 sourceList 为 {@link Page} 对象时，该方法会创建一个新的 Page 对象，
     * 并将 sourceList 中的分页元数据复制到新对象中，然后将 targetList 的内容填充进去。
     * 适用于将数据库查询出的 Entity 分页列表转化为 VO 分页列表。
     *
     * @param sourceList 源集合（通常是带有分页信息的 Page 对象）
     * @param targetList 目标集合（已经转化后的数据，如 VO 列表）
     * @param <T> 源数据类型
     * @param <R> 目标数据类型
     * @return 如果 sourceList 是 Page，则返回包含相同分页信息的 Page 对象；否则直接返回 targetList。
     */
    public static <T, R> List<R> toPage(List<T> sourceList, List<R> targetList) {
        if (sourceList instanceof Page<?> page) {
            Page<R> result = new Page<>();
            BeanUtils.copyProperties(page, result);
            result.clear();
            result.addAll(targetList);
            return result;
        }
        return targetList;
    }
}

