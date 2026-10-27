package com.twinkle.web.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.twinkle.common.constant.Constants;
import com.twinkle.common.core.domain.AjaxResultNew;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/** 登录与修改密码响应，保持凭据位于code/msg同级；失败不输出凭据。 */
@Getter
@Setter
@Schema(title = "登录响应")
public class LoginResponse extends AjaxResultNew<Void> {
  private static final long serialVersionUID = 1L;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "认证令牌；失败时不返回")
  private String token;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonProperty(Constants.PWD_EXPIRE)
  @Schema(description = "密码是否过期；失败时不返回")
  private Boolean pwdExpire;
}
