package com.twinkle.demo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 同可见范围的申请状态计数。 */
@Data
public class ApplicationCountVO {
  @Schema(description = "业务状态") private String status;
  @Schema(description = "该状态记录数量") private long count;
}
