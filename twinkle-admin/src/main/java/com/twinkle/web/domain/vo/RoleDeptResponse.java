package com.twinkle.web.domain.vo;

import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.TreeSelect;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** 角色部门选择协议，checkedKeys与depts保持顶层字段。 */
@Getter
@Setter
@Schema(title = "角色部门树响应")
public class RoleDeptResponse extends AjaxResultNew<Void> {
  private static final long serialVersionUID = 1L;
  @Schema(description = "已选部门ID")
  private List<Long> checkedKeys;
  @Schema(description = "现有可选部门树")
  private List<TreeSelect> depts;
}
