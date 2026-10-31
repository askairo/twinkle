package com.twinkle.web.domain.vo;

import com.twinkle.common.core.domain.ApiResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/** 单文件本地上传成功协议，异常由统一错误信封处理。 */
@Getter
@Setter
@Schema(title = "本地上传响应")
public class LocalUploadResponse extends ApiResult<Void> {
  private static final long serialVersionUID = 1L;

  @Schema(description = "文件访问地址")
  private String url;

  @Schema(description = "存储文件路径")
  private String fileName;

  @Schema(description = "存储文件名称")
  private String newFileName;

  @Schema(description = "原始文件名称，允许为空")
  private String originalFilename;
}
