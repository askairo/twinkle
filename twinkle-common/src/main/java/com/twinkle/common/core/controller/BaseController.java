package com.twinkle.common.core.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.page.PageDomain;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.core.page.TableSupport;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.PageUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.sql.SqlUtil;
import java.beans.PropertyEditorSupport;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

/**
 * web层通用数据处理
 *
 * @author twinkle
 */
public class BaseController {
  protected final Logger logger = LoggerFactory.getLogger(this.getClass());

  /** 将前台传递过来的日期格式的字符串，自动转化为Date类型 */
  @InitBinder
  public void initBinder(WebDataBinder binder) {
    // Date 类型转换
    binder.registerCustomEditor(
        Date.class,
        new PropertyEditorSupport() {
          @Override
          public void setAsText(String text) {
            setValue(DateUtils.parseDate(text));
          }
        });
  }

  /** 设置请求分页数据 */
  protected void startPage() {
    PageUtils.startPage();
  }

  /** 设置请求分页数据 指定页面大小，用于导出，限制导出数量 */
  protected void startPage(Integer pageSize) {
    PageUtils.startPage(pageSize);
  }

  /** 设置请求排序数据 */
  protected void startOrderBy() {
    PageDomain pageDomain = TableSupport.buildPageRequest();
    if (StringUtils.isNotEmpty(pageDomain.getOrderBy())) {
      String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
      PageHelper.orderBy(orderBy);
    }
  }

  /** 设置请求排序数据(指定前缀) */
  protected void startOrderByPrefix(String prefix) {
    PageDomain pageDomain = TableSupport.buildPageRequest();
    if (StringUtils.isNotEmpty(pageDomain.getOrderBy())) {
      String orderBy = prefix + SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
      PageHelper.orderBy(orderBy);
    }
  }

  /** 设置请求排序数据(指定排序字段) */
  protected void startOrderBy(String orderBy) {
    startPage();
    PageHelper.orderBy(orderBy);
  }

  /** 清理分页的线程变量 */
  protected void clearPage() {
    PageUtils.clearPage();
  }

  /** 响应请求分页数据 */
  protected <T> TableDataInfo<List<T>> getDataTable(List<T> list) {
    TableDataInfo<List<T>> rspData = new TableDataInfo<>();
    rspData.setCode(HttpStatus.SUCCESS);
    rspData.setMsg("查询成功");
    rspData.setRows(list);
    rspData.setTotal(new PageInfo<>(list).getTotal());
    return rspData;
  }

  /** @return 无业务载荷的默认成功响应 */
  public AjaxResultNew<Void> success() {
    return AjaxResultNew.success();
  }

  /** @param rows 受影响行数 @return 正数成功，零或负数失败的无载荷结果 */
  protected AjaxResultNew<Void> toAjax(int rows) {
    return AjaxResultNew.fromRows(rows);
  }

  /** @param result 原操作结果 @return 保持原布尔语义的无载荷结果 */
  protected AjaxResultNew<Void> toAjax(boolean result) {
    return result ? AjaxResultNew.success() : AjaxResultNew.error();
  }

  /** 页面跳转 */
  public String redirect(String url) {
    return StringUtils.format("redirect:{}", url);
  }

  /** 获取用户缓存信息 */
  public LoginUser getLoginUser() {
    return SecurityUtils.getLoginUser();
  }

  /** 获取登录用户id */
  public Long getUserId() {
    return getLoginUser().getUserId();
  }

  /** 获取登录部门id */
  public Long getDeptId() {
    return getLoginUser().getDeptId();
  }

  /** 获取登录用户名 */
  public String getUsername() {
    return getLoginUser().getUsername();
  }

  /** 获取登录用户姓名 */
  public String getNickName() {
    return getLoginUser().getUser().getNickName();
  }

  public String getDeptName() {
    return getLoginUser().getUser().getDept().getDeptName();
  }
}

