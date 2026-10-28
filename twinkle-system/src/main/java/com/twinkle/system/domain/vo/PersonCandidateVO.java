package com.twinkle.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 选人候选白名单：仅身份三字段，不含手机/邮箱/角色。nickName 即显示名。 */
@Data
@Schema(description = "选人候选")
public class PersonCandidateVO {
  @Schema(description = "用户ID")
  private Long userId;

  @Schema(description = "账号")
  private String userName;

  @Schema(description = "显示名（昵称）")
  private String nickName;
}
