package com.twinkle.system.domain.vo;

import lombok.Data;

@Data
public class FileUploadRecordVo {
  private String fileName;
  private String bucketName;
  private String contentType;
}
