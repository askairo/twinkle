package com.twinkle.web.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.system.domain.SysPost;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** 用户编辑协议：data为用户，角色/岗位选项与已选ID位于顶层。 */
@Getter
@Setter
@Schema(title = "用户编辑响应")
public class UserEditorResponse extends AjaxResultNew<SysUser> {
  private static final long serialVersionUID = 1L;
  @Schema(description = "可选角色，沿用现有管理员角色过滤规则")
  private List<SysRole> roles;
  @Schema(description = "可选岗位")
  private List<SysPost> posts;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "已选岗位ID；新增模式省略")
  private List<Long> postIds;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "已选角色ID；新增模式省略")
  private List<Long> roleIds;
}
