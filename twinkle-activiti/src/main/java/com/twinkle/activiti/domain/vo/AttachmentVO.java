package com.twinkle.activiti.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
@Schema(title = "流程附件")
public class AttachmentVO {

    @Schema(description = "附件ID")
    private String fileId;

    @Schema(description = "附件名")
    private String fileName;

    //@Schema(description = "附件描述")
    private String description;

    //@Schema(description = "附件类型")
    private String type;

    private String taskId;


}

