package com.twinkle.common.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.twinkle.common.core.domain.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 业务汇率对象 biz_exchange_rate
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Schema(title = "汇率对象",description = "用于新增，修改，列表集合。")
@ExcelIgnoreUnannotated
public class ExchangeRate extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Schema(description = "ID")
    private Long id;

    /** 币种 */
    @ExcelProperty("币种")
    @Schema(description = "币种")
    private String currency;

    /** 汇率 */
    @ExcelProperty("汇率")
    @Schema(description = "汇率")
    private Double exchangeRate;

    /** 汇率 */
    @ExcelProperty("备注")
    @Schema(description = "备注")
    private String remark;


    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("currency", getCurrency())
            .append("exchangeRate", getExchangeRate())
            .append("remark", getRemark())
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

