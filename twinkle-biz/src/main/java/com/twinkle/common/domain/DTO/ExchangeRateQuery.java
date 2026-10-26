package com.twinkle.common.domain.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.annotation.Excel;
import com.twinkle.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 业务汇率对象 biz_exchange_rate
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Builder
@Schema(title = "汇率查询对象")
public class ExchangeRateQuery
{

   
    /** 币种 */
    @Schema(description = "币种")
    private String currency;

    /**
     * 当前记录起始索引
     */
    @Schema(description = "当前记录起始索引")
    public String pageNum;

    /**
     * 每页显示记录数
     */
    @Schema(description = "每页显示记录数")
    public String pageSize;

    /** 排序 */
    @Schema(description = "排序")
    private String isAsc;

    /**
     * 排序列
     */
    @Schema(description = "排序字段 审批完成页面是approvedTime 其它页面是createTime")
    public String orderByColumn;

    /** 创建人ID */
    @Schema(description = "创建人ID")
    private Long createId;

    @Schema(description = "开始创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String beginTime;

    @Schema(description = "结束创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String endTime;

}

