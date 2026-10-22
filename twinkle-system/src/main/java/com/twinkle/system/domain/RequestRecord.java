package com.twinkle.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.twinkle.common.core.domain.BaseEntity;

/**
 * 请求记录对象 sys_request_record
 * 
 * @author jackyfan
 * @date 2024-11-05
 */
@Data
@Builder
@TableName(value = "sys_request_record")
public class RequestRecord extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 功能编码 */
    private String functionCode;

    /** 源系统 */
    private String sourceSystem;

    /** 目标系统 */
    private String targetSystem;

    /** 状态 */
    private Integer status;

    /** 请求数据 */
    private String data;

    /** 返回结果 */
    private String result;

    /** 请求链路id */
    private String requestId;


    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("functionCode", getFunctionCode())
            .append("sourceSystem", getSourceSystem())
            .append("targetSystem", getTargetSystem())
            .append("status", getStatus())
            .append("data", getData())
            .append("result", getResult())
            .append("requestId", getRequestId())
            .append("remark", getRemark())
            .append("isDel", getIsDel())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}

