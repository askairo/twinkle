package com.twinkle.web.domain.vo;

import com.twinkle.common.core.domain.ApiResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/** 多文件上传保持历史逗号拼接字符串协议，不改成数组。 */
@Getter
@Setter
@Schema(title = "本地批量上传响应")
public class LocalUploadsResponse extends ApiResult<Void> {
  private static final long serialVersionUID = 1L;

  @Schema(description = "逗号拼接的访问地址")
  private String urls;

  @Schema(description = "逗号拼接的存储路径")
  private String fileNames;

  @Schema(description = "逗号拼接的存储名称")
  private String newFileNames;

  @Schema(description = "逗号拼接的原始名称")
  private String originalFilenames;
}
