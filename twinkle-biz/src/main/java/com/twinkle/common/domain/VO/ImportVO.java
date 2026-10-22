package com.twinkle.common.domain.VO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * 描述: 导入结果 VO
 *
 * <p>创建日期: 2025-12-17
 *
 * @author dingsheng
 */
@Getter
@Builder
@Schema(title = "导入结果 VO")
public class  ImportVO<T> {

  @Schema(description = "导入结果 1-成功 0-失败")
  private int code;

  @Schema(description = "消息")
  private String message;

  @Schema(description = "文件ID 导入后返回的文件id（失败的数据及原因）")
  private String fileId;

  @Schema(description = "列表数据（成功的数据）")
  private List<T> data;
}

