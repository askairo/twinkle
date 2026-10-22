package com.twinkle.system.domain.vo.userhandover;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 用户停用信息 todoVO
 *
 * <p>创建日期: 2025-08-20
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "用户停用信息 VO")
public class UserDeactivateVO {

  @Schema(description = "ID")
  private Long userId;

  @Schema(description = "名称")
  private String userName;

  @Schema(description = "昵称")
  private String nickname;

  @Schema(description = "部门")
  private String deptName;

  @Schema(description = "上级")
  private String leaderName;

  @Schema(description = "停用时间")
  private LocalDate deactivateTime;
}

