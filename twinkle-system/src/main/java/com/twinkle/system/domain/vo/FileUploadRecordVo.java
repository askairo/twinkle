package com.twinkle.system.domain.vo;

import lombok.Data;

import java.io.InputStream;

@Data
public class FileUploadRecordVo {
    private String fileName;
    private String bucketName;
    private String contentType;
}

