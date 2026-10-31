package com.twinkle.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
    title = "文件预览VO",
    description =
        "使用方式见：https://help.aliyun.com/zh/imm/user-guide/getting-started-3?spm=a2c4g.11186623.help-menu-62354.d_2_4_3_0.3c0c6d081cPHvK&scm=20140722.H_468066._.OR_help-T_cn~zh-V_1")
public record FilePreviewVO(
    @Schema(description = "文件预览token") String accessToken,
    @Schema(description = "文件预览token过期时间") String accessTokenExpiredTime,
    @Schema(description = "文件刷新token") String refreshToken,
    @Schema(description = "文件刷新token过期时间") String refreshTokenExpiredTime,
    @Schema(description = "文件预览地址") String url) {
  public static FilePreviewVO of(
      String accessToken,
      String accessTokenExpiredTime,
      String refreshToken,
      String refreshTokenExpiredTime,
      String url) {
    return new FilePreviewVO(
        accessToken, accessTokenExpiredTime, refreshToken, refreshTokenExpiredTime, url);
  }
}
