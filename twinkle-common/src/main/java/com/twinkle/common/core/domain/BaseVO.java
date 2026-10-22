package com.twinkle.common.core.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.annotation.Excel;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * VO基类
 * VO（View Object）：显示层对象，通常是 Web 向模板渲染引擎层传输的对象
 * 
 * @author twinkle
 */
@Data
public class BaseVO
{
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "创建人ID",hidden = true)
    private Long createId;

    @Schema(description = "创建人",hidden = true)
    private String createBy;

    @Schema(description = "创建人姓名",hidden = true)
    private String createName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间",hidden = true)
    private Date createTime;

    @Schema(description = "更新人ID",hidden = true)
    private String updateId;

    @Schema(description = "更新人",hidden = true)
    private String updateBy;

    @Schema(description = "更新人姓名")
    private String updateName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updateTime;

    /** 备注 */
    @Schema(description = "备注",hidden = true)
    private String remark;

    /** 是否删除 */
    @Schema(description = "是否删除",hidden = true)
    private Integer isDel;

}

