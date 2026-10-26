package com.twinkle.system.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.twinkle.common.core.domain.BaseEntity;

/**
 * 系统编码对象 sys_code
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@ExcelIgnoreUnannotated
public class SysCode extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 序列名称 */
    @ExcelProperty("序列名称")
    private String name;

    /** 序列编码 */
    @ExcelProperty("序列编码")
    private String code;

    /** 是否删除 */
    @ExcelProperty("是否删除")
    private Integer isDel;

    /** 创建人ID */
    @ExcelProperty("创建人ID")
    private Long createId;

    /** 创建人姓名 */
    @ExcelProperty("创建人姓名")
    private String createName;

    /** 修改人 */
    @ExcelProperty("修改人")
    private Long updateId;

    /** 修改人 */
    @ExcelProperty("修改人")
    private String updateName;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }
    public void setName(String name) 
    {
        this.name = name;
    }

    public String getName() 
    {
        return name;
    }
    public void setCode(String code) 
    {
        this.code = code;
    }

    public String getCode() 
    {
        return code;
    }
    public void setIsDel(Integer isDel) 
    {
        this.isDel = isDel;
    }

    public Integer getIsDel() 
    {
        return isDel;
    }
    public void setCreateId(Long createId) 
    {
        this.createId = createId;
    }

    public Long getCreateId() 
    {
        return createId;
    }
    public void setCreateName(String createName) 
    {
        this.createName = createName;
    }

    public String getCreateName() 
    {
        return createName;
    }
    public void setUpdateId(Long updateId) 
    {
        this.updateId = updateId;
    }

    public Long getUpdateId() 
    {
        return updateId;
    }
    public void setUpdateName(String updateName) 
    {
        this.updateName = updateName;
    }

    public String getUpdateName() 
    {
        return updateName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("name", getName())
            .append("code", getCode())
            .append("isDel", getIsDel())
            .append("createTime", getCreateTime())
            .append("createBy", getCreateBy())
            .append("createId", getCreateId())
            .append("createName", getCreateName())
            .append("updateTime", getUpdateTime())
            .append("updateBy", getUpdateBy())
            .append("updateId", getUpdateId())
            .append("updateName", getUpdateName())
            .toString();
    }
}

