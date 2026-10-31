package com.twinkle.bizexample.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 同过滤、同权限的状态计数。 */
@Data
public class BizExampleCountVO {
  @Schema(description = "业务状态")
  private String status;

  @Schema(description = "该状态记录数量")
  private long count;
}
