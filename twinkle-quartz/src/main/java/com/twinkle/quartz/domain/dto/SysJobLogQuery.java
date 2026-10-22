package com.twinkle.quartz.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.twinkle.common.annotation.Excel;
import com.twinkle.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serial;
import java.util.Date;

/**
 * 定时任务调度日志表 sys_job_log
 *
 * @author twinkle
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(title = "定时任务调度日志信息-查询条件")
public class SysJobLogQuery extends BaseEntity {
    /**
     * 任务名称
     */
    @Schema(description = "任务名称")
    private String jobName;

    /**
     * 任务组名
     */
    @Schema(description = "任务组名")
    private String jobGroup;

    /**
     * 调用目标字符串
     */
    @Schema(description = "调用目标字符串")
    private String invokeTarget;

    /**
     * 执行状态（0正常 1失败）
     */
    @Schema(description = "执行状态 0=正常,1=失败")
    private String status;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    private String beginTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    private String endTime;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("jobName", getJobName())
                .append("jobGroup", getJobGroup())
                .append("status", getStatus())
                .append("beginTime", getBeginTime())
                .append("endTime", getEndTime())
                .toString();
    }
}

