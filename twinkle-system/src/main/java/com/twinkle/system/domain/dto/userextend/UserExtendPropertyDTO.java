package com.twinkle.system.domain.dto.userextend;

import com.twinkle.system.domain.UserExtendProperty;
import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * 描述: 用户扩展属性 DTO
 *
 * <p>创建日期: 2025-07-11
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "用户扩展属性")
public class UserExtendPropertyDTO {
  /** 属性类型 */
  @NotBlank(message = "属性类型 必填")
  @Schema(description = "属性类型字典： sys_user_extend_property_type")
  private String type;

  /** 属性值 */
  @NotBlank(message = "属性值 必填")
  @Schema(description = "属性值", required = true)
  private String value;

  /**
   * DTO TO Entity
   *
   * @return UserExtendProperty
   */
  public UserExtendProperty toEntity(Long userId) {
    UserExtendProperty userExtendProperty = new UserExtendProperty();
    BeanUtils.copyProperties(this, userExtendProperty);
    userExtendProperty.setUserId(userId);
    return userExtendProperty;
  }
}

