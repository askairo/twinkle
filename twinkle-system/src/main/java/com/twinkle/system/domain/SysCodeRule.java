package com.twinkle.system.domain;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.twinkle.common.core.domain.BaseEntity;

/**
 * 系统编码规则对象 sys_code_rule
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@ExcelIgnoreUnannotated
public class SysCodeRule extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 序列ID */
    @ExcelProperty("序列ID")
    private Long codeId;

    /** 类型 */
    @ExcelProperty("类型")
    private String type;

    /** 模板 */
    @ExcelProperty("模板")
    private String template;

    /** 序列号 */
    @ExcelProperty("序列号")
    private Long serialNumber;

    /** 补零位数 */
    @ExcelProperty("补零位数")
    private Integer zeroPadding;

    @ExcelProperty("长度")
    private Integer length;

    /** 步长 */
    @ExcelProperty("步长")
    private Integer step;

    /** 模式 */
    @ExcelProperty("模式")
    private String model;

    /** 循环 */
    @ExcelProperty("循环")
    private String cycle;

    /** 当前日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty("当前日期")
  @DateTimeFormat("yyyy-MM-dd")
  @ColumnWidth(30)
    private Date curDate;

    /** 组合顺序 */
    @ExcelProperty("组合顺序")
    private Integer sort;


    public enum Type {
        /**
         * 常量
         */
        CONSTANT("10"),
        /**
         * 日期
         */
        DATE("20"),
        /**
         * 流水
         */
        SEQ("30"),
        /**
         * 自定义
         */
        CUSTOM("40");

        private String value;

        Type(String value) {
            this.value = value;
        }

        public String value() {
            return this.value;
        }

        public boolean equals(String anValue) {
            return this.value.equals(anValue);
        }
    }

    public enum CYCLETYPE {
        DAY("day"),
        MON("mon"),
        YEAR("year"),
        NOT("not");
        private String value;
        CYCLETYPE(String value) {
            this.value = value;
        }

        public String value() {
            return this.value;
        }
    }
    public String dateString() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(template));
    }

    public boolean randomMode() {
        return "random".equals(model);
    }
    public boolean overLength() {
        if(getLength()!=null){
            return serialNumber.toString().length() > getLength();
        }else{
            return false;
        }

    }
    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("codeId", getCodeId())
            .append("type", getType())
            .append("template", getTemplate())
            .append("serialNumber", getSerialNumber())
            .append("zeroPadding", getZeroPadding())
            .append("step", getStep())
            .append("model", getModel())
            .append("cycle", getCycle())
            .append("curDate", getCurDate())
            .append("sort", getSort())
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

