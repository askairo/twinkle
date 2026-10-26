package com.twinkle.common.constants.domain.vo;

import com.twinkle.common.enums.WorkflowStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程状态统计VO
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Schema(title = "流程状态统计")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkflowStatusStatVO {

    @Schema(description = "状态值，用于前端")
    private Integer key;

    @Schema(description = "流程状态值，SQL统计时使用", hidden = true)
    private Integer workflowStatus;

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

    public String getTitle() {
        Integer workflowStatus_ = getWorkflowStatus();
        if(workflowStatus_!=null){
            return WorkflowStatus.getInfoByCode(workflowStatus_);
        }else{
            return "";
        }

    }

    public Integer getKey() {
        if (getWorkflowStatus() != null) {
            return getWorkflowStatus();
        } else {
            return null;
        }

    }
}

