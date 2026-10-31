package com.twinkle.web.controller.common;

import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.system.appservice.FileStorageAppService;
import com.twinkle.system.domain.FileUploadRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Twinkle 认证文件接口，兼容既有 /oss 路径但与具体存储提供者解耦。 */
@RestController
@RequestMapping("/oss")
@Tag(name = "Twinkle 文件存储")
@RequiredArgsConstructor
public class OSSController {
  private final FileStorageAppService storage;

  /**
   * 上传文件。
   *
   * @param file 文件内容
   * @return 文件标识
   */
  @PostMapping("/upload")
  @Operation(summary = "上传文件")
  public ApiResult<String> upload(@RequestParam("file") MultipartFile file) {
    return ApiResult.success("上传成功", storage.upload(file));
  }

  /**
   * 下载本人文件，管理员可访问所有模板文件。
   *
   * @param fileId 文件标识
   * @return 附件流，不内联执行用户内容
   */
  @GetMapping({"/download", "/getObject"})
  @Operation(summary = "下载文件")
  public ResponseEntity<InputStreamResource> download(@RequestParam String fileId) {
    FileUploadRecord record = storage.requireAccess(fileId);
    String filename = record.getFileName() == null ? fileId : record.getFileName();
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build()
                .toString())
        .header("X-Content-Type-Options", "nosniff")
        .body(new InputStreamResource(storage.open(fileId)));
  }

  /**
   * 为已授权文件创建短期访问链接。
   *
   * @param fileId 文件标识
   * @return 签名链接；不得记录到请求日志
   */
  @GetMapping("/url")
  @Operation(summary = "获取短期文件链接")
  public ApiResult<String> url(@RequestParam String fileId) {
    return ApiResult.success("成功", storage.url(fileId));
  }
}
