package com.twinkle.web.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.twinkle.common.core.domain.AjaxResultNew;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/** 保持验证码顶层字段协议；未启用时省略challenge，失败时只返回code/msg。 */
@Getter
@Setter
@Schema(title = "验证码响应")
public class CaptchaResponse extends AjaxResultNew<Void> {
  private static final long serialVersionUID = 1L;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "是否启用验证码；失败时不返回")
  private Boolean captchaEnabled;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "验证码标识；未启用时不返回")
  private String uuid;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "验证码图片Base64；未启用时不返回")
  private String img;
}
