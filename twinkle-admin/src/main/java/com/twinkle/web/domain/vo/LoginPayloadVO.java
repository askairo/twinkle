package com.twinkle.web.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/** 由认证应用服务产生的登录凭据载荷。 */
@Schema(title = "登录凭据")
public record LoginPayloadVO(
    @Schema(description = "认证令牌") String token, @Schema(description = "密码是否过期") boolean pwdExpire) {
  /**
   * @return 不含令牌的诊断说明
   */
  @Override
  public String toString() {
    return "LoginPayloadVO[credentials=redacted]";
  }
}
