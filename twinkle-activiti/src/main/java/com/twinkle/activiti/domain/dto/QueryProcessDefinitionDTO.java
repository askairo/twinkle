package com.twinkle.activiti.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程定义 DTO
 *
 * @author dingsheng
 * @date 2024/8/01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程定义")
public class QueryProcessDefinitionDTO {


    @Schema(description = "排序字段 deployTime_")
    public String orderByColumn;
    @Schema(description = "排序的方向(asc-顺序 desc-倒序 默认asc)")
    public String isAsc;
    @Schema(description = "流程名称")
    private String name;
    @Schema(description = "流程KEY")
    private String key;
    @Schema(description = "流程实例状态 1 激活 2 挂起")
    private Integer suspendState;
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String beginTime;
    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String endTime;

}

