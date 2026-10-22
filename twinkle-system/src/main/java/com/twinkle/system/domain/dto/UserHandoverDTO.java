package com.twinkle.system.domain.dto;

import com.twinkle.system.domain.UserHandover;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * 描述: 用户交接记录 DTO
 *
 * <p>创建日期: 2025-08-20
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "用户交接记录")
public class UserHandoverDTO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 交接人ID */
  @NotNull(message = "交接人ID 必填")
  @Schema(description = "交接人ID", required = true)
  private Long handoverFrom;

  /** 接收人ID */
  @NotNull(message = "接收人ID 必填")
  @Schema(description = "接收人ID", required = true)
  private Long handoverTo;

  /** 备注 */
  @Schema(description = "备注")
  private String remark;

  /**
   * DTO TO Entity
   *
   * @return UserHandover
   */
  public UserHandover toEntity() {
    UserHandover userHandover = new UserHandover();
    BeanUtils.copyProperties(this, userHandover);
    return userHandover;
  }
}

