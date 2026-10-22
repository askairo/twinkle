package com.twinkle.common.domain.VO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * 描述: 处理结果 VO
 *
 * <p>创建日期: 2026-01-27
 *
 * @author dingsheng
 */
@Getter
@Builder
@Schema(title = "处理结果 VO")
public class ExecuteVO {

  @Schema(description = "导入结果 1-成功 0-失败")
  private int code;

  @Schema(description = "消息")
  private String message;

  @Schema(description = "业务标识")
  private String bizKey;

  @Schema(description = "业务标识名称")
  private String bizKeyName;

  public boolean isFail() {
    return 0 == code;
  }
}

