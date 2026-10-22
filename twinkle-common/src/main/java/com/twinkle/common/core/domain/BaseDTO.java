package com.twinkle.common.core.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.twinkle.common.annotation.Excel;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * DTO基类
 * DTO（Data Transfer Object）：数据传输对象，Service 或 Manager 向外传输的对象。
 * 
 * @author jackyfan
 */
@Data
public class BaseDTO
{
    /** 搜索值 */
    @JsonIgnore
    private String searchValue;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "创建者ID",hidden = true)
    private Long createId;

    @Schema(description = "创建者账号",hidden = true)
    private String createBy;

    @Schema(description = "创建者姓名",hidden = true)
    private String createName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间",hidden = true)
    private Date createTime;

    @Schema(description = "更新人Id",hidden = true)
    private Long updateId;

    @Schema(description = "更新人账号",hidden = true)
    private String updateBy;

    @Schema(description = "更新人姓名",hidden = true)
    private String updateName;

    /** 更新时间 */
    @Schema(description = "更新时间",hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "是否删除",hidden = true)
    private Integer isDel;

    public void setCreatorInfoWithAdmin(){
        this.createBy="admin";
        this.createId=1L;
        this.createName="管理员";
    }

    public void setUpdateInfoWithAdmin(){
        this.updateBy="admin";
        this.updateId=1L;
        this.updateName="管理员";
    }

}

