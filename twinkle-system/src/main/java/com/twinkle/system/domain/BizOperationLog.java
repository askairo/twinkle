package com.twinkle.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.annotation.LogField;
import com.twinkle.common.utils.DateUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 业务操作日志对象 biz_operation_log
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "biz_operation_log")
public class BizOperationLog {
    /**
     * 业务模块
     */
    @TableField(exist = false)
    public static final String bizModel1 = "biz_operation_log";

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @LogField(name = "操作日志集合",isList = true)
    @TableField(exist = false)
    private List<BizOperationLog> logs =new ArrayList<>();

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务ID关联业务主键
     */
    private Long bizId;

    /**
     * 业务模块供应商：supplier 商品：product
     */
    private String bizModel;

    /**
     * 操作类型 值来自BusinessType
     */
    private Integer operateType;

    /**
     * 操作人账号
     */
    private String operator;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 操作时间
     */
    @LogField(name = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:SS")
    private Date operateTime;

    /**
     * 操作内容
     */
    @LogField(name = "日志内容")
    private String content;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDel;
}

