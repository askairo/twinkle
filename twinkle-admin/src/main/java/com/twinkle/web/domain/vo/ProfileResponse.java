package com.twinkle.web.domain.vo;

import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.entity.SysUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/** 保持个人资料data与角色、岗位展示字段位置。 */
@Getter
@Setter
@Schema(title = "个人资料响应")
public class ProfileResponse extends AjaxResultNew<SysUser> {
  private static final long serialVersionUID = 1L;
  @Schema(description = "角色名称集合")
  private String roleGroup;
  @Schema(description = "岗位名称集合")
  private String postGroup;
}
