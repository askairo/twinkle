package com.twinkle.system.domain.vo;

import jakarta.validation.constraints.NotNull;
import java.io.InputStream;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BizFile {
  /** 文件名称+扩展名 */
  @NotNull private String fileName;

  @NotNull private InputStream inputStream;
  private String contentType;
}
