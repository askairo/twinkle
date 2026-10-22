package com.twinkle.activiti.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "业务流程")
public class WorkflowCommentVO {
    @Schema(description = "业务ID关联业务主键")
    private Long bizId;

    @Schema(description = "评论")
    private String comment;
}

