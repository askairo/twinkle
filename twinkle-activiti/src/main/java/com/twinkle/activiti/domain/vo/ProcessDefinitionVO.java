package com.twinkle.activiti.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 流程定义 VO
 *
 * @author dingsheng
 * @date 2024/8/01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "流程定义")
public class ProcessDefinitionVO {

    @Schema(description = "流程ID")
    private String id;

    @Schema(description = "流程名称")
    private String name;

    @Schema(description = "流程KEY")
    private String key;

    @Schema(description = "版本")
    private int version;

    @Schema(description = "部署ID")
    private String deploymentId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "部署时间")
    private Date deploymentTime;

    @Schema(description = "流程实例状态 1 激活 2 挂起")
    private Integer suspendState;

    @Schema(description = "流程文件名称")
    private String resourceName;

}

