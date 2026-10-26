package com.twinkle.quartz.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.twinkle.common.utils.easyexcel.converter.ReadConverterExpConverter;
import com.twinkle.common.annotation.ReadConverterExp;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import java.io.Serial;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.twinkle.common.core.domain.BaseEntity;

/**
 * 定时任务调度日志表 sys_job_log
 *
 * @author twinkle
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ExcelIgnoreUnannotated
public class SysJobLog extends BaseEntity {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * ID
     */
    @ExcelProperty("日志序号")
    private Long jobLogId;

    /**
     * 任务名称
     */
    @ExcelProperty("任务名称")
    private String jobName;

    /**
     * 任务组名
     */
    @ExcelProperty("任务组名")
    private String jobGroup;

    /**
     * 调用目标字符串
     */
    @ExcelProperty("调用目标字符串")
    private String invokeTarget;

    /**
     * 日志信息
     */
    @ExcelProperty("日志信息")
    private String jobMessage;

    /**
     * 执行状态（0正常 1失败）
     */
    @ExcelProperty(value = "执行状态", converter = ReadConverterExpConverter.class)
  @ReadConverterExp("0=正常,1=失败")
    private String status;

    /**
     * 异常信息
     */
    @ExcelProperty("异常信息")
    private String exceptionInfo;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("开始时间")
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /**
     * 停止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("停止时间")
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date stopTime;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("jobLogId", getJobLogId())
                .append("jobName", getJobName())
                .append("jobGroup", getJobGroup())
                .append("jobMessage", getJobMessage())
                .append("status", getStatus())
                .append("exceptionInfo", getExceptionInfo())
                .append("startTime", getStartTime())
                .append("stopTime", getStopTime())
                .toString();
    }
}

