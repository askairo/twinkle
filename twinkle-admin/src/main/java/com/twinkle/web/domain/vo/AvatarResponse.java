package com.twinkle.web.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.twinkle.common.core.domain.AjaxResultNew;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/** 保持头像imgUrl顶层字段；失败时仅返回code/msg。 */
@Getter
@Setter
@Schema(title = "头像上传响应")
public class AvatarResponse extends AjaxResultNew<Void> {
  private static final long serialVersionUID = 1L;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "头像文件的受控读取路径；失败时不返回")
  private String imgUrl;
}
