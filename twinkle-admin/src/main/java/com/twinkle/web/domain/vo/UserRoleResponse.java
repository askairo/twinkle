package com.twinkle.web.domain.vo;

import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** 用户角色授权查询的顶层user/roles协议。 */
@Getter
@Setter
@Schema(title = "用户角色授权响应")
public class UserRoleResponse extends AjaxResultNew<Void> {
  private static final long serialVersionUID = 1L;
  @Schema(description = "授权目标用户")
  private SysUser user;
  @Schema(description = "沿用既有可选范围的角色集合")
  private List<SysRole> roles;
}
