package com.twinkle.activiti.domain.dto;

import cn.hutool.core.lang.UUID;
import com.twinkle.activiti.domain.ActHiAttachment;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(title = "流程附件")
public class AttachmentDTO {

  @Schema(description = "附件ID", requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "附件ID不能为空")
  private String fileId;

  @Schema(description = "附件名", required = true)
  @NotBlank(message = "附件名不能为空")
  private String fileName;

  @Schema(description = "附件描述")
  private String description;

  @Schema(description = "附件类型")
  private String type;

  public ActHiAttachment toActHiAttachment() {
    ActHiAttachment actHiAttachment = new ActHiAttachment();
    actHiAttachment.setId(UUID.fastUUID().toString());
    actHiAttachment.setUrl(fileId);
    actHiAttachment.setName(fileName);
    actHiAttachment.setDescription(description);
    actHiAttachment.setRev(1L);
    actHiAttachment.setDescription(description);
    actHiAttachment.setType(type);
    return actHiAttachment;
  }
}

