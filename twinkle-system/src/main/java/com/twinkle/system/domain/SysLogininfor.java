package com.twinkle.system.domain;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.twinkle.common.utils.easyexcel.converter.ReadConverterExpConverter;
import com.twinkle.common.annotation.ReadConverterExp;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.core.domain.BaseEntity;

/**
 * 系统访问记录表 sys_logininfor
 * 
 * @author twinkle
 */
@ExcelIgnoreUnannotated
public class SysLogininfor extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** ID */
    @ExcelProperty("序号")
    private Long infoId;

    /** 用户账号 */
    @ExcelProperty("用户账号")
    private String userName;

    /** 登录状态 0成功 1失败 */
    @ExcelProperty(value = "登录状态", converter = ReadConverterExpConverter.class)
  @ReadConverterExp("0=成功,1=失败")
    private String status;

    /** 登录IP地址 */
    @ExcelProperty("登录地址")
    private String ipaddr;

    /** 登录地点 */
    @ExcelProperty("登录地点")
    private String loginLocation;

    /** 浏览器类型 */
    @ExcelProperty("浏览器")
    private String browser;

    /** 操作系统 */
    @ExcelProperty("操作系统")
    private String os;

    /** 提示消息 */
    @ExcelProperty("提示消息")
    private String msg;

    /** 访问时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("访问时间")
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
  @ColumnWidth(30)
    private Date loginTime;

    public Long getInfoId()
    {
        return infoId;
    }

    public void setInfoId(Long infoId)
    {
        this.infoId = infoId;
    }

    public String getUserName()
    {
        return userName;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getIpaddr()
    {
        return ipaddr;
    }

    public void setIpaddr(String ipaddr)
    {
        this.ipaddr = ipaddr;
    }

    public String getLoginLocation()
    {
        return loginLocation;
    }

    public void setLoginLocation(String loginLocation)
    {
        this.loginLocation = loginLocation;
    }

    public String getBrowser()
    {
        return browser;
    }

    public void setBrowser(String browser)
    {
        this.browser = browser;
    }

    public String getOs()
    {
        return os;
    }

    public void setOs(String os)
    {
        this.os = os;
    }

    public String getMsg()
    {
        return msg;
    }

    public void setMsg(String msg)
    {
        this.msg = msg;
    }

    public Date getLoginTime()
    {
        return loginTime;
    }

    public void setLoginTime(Date loginTime)
    {
        this.loginTime = loginTime;
    }
}

