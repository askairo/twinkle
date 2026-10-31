package com.twinkle.web.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.workbench.domain.vo.PersonalWorkbenchCapabilitiesVO;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

/** getInfo显式顶层协议，不返回会话内部对象。 */
@Getter
@Setter
@Schema(title = "当前会话信息")
public class SessionInfoResponse extends ApiResult<Void> {
  private static final long serialVersionUID = 1L;

  @Schema(description = "当前登录用户")
  private SysUser user;

  @Schema(description = "角色标识集合")
  private Set<String> roles;

  @Schema(description = "岗位名称集合")
  private Set<String> posts;

  @Schema(description = "权限标识集合")
  private Set<String> permissions;

  @Schema(description = "平台店铺标识集合")
  private List<String> platformStores;

  @Schema(description = "字段权限集合")
  private Set<String> columnPermissions;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "可选个人工作台能力声明；未配置时省略")
  private PersonalWorkbenchCapabilitiesVO personalWorkbench;
}
