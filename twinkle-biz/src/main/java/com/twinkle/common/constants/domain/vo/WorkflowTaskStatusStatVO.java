package com.twinkle.common.constants.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程任务状态 数据VO
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Schema(title = "流程状态统计")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkflowTaskStatusStatVO {

    @Schema(description = "状态值，待审批-0 已审批-1")
    private Integer key;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String title;

    /**
     * 数量
     */
    @Schema(description = "数量")
    private int count;

}

