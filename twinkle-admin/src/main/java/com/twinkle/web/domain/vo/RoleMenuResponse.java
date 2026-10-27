package com.twinkle.web.domain.vo;

import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.TreeSelect;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** 角色菜单选择协议，checkedKeys与menus均保持顶层字段。 */
@Getter
@Setter
@Schema(title = "角色菜单树响应")
public class RoleMenuResponse extends AjaxResultNew<Void> {
  private static final long serialVersionUID = 1L;
  @Schema(description = "已选菜单ID")
  private List<Long> checkedKeys;
  @Schema(description = "现有可选菜单树")
  private List<TreeSelect> menus;
}
