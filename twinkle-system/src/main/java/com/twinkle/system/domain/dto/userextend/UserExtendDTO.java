package com.twinkle.system.domain.dto.userextend;

import com.twinkle.system.domain.UserExtendProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.CollectionUtils;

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
public class UserExtendDTO {

  /** 用户ID */
  @NotNull(message = "用户ID 必填")
  @Schema(description = "用户ID")
  private Long userId;

  private List<UserExtendPropertyDTO> userExtendPropertyDTOList;

  /**
   * DTO TO Entity
   *
   * @return UserExtendProperty
   */
  public List<UserExtendProperty> toEntitys() {
    if (CollectionUtils.isEmpty(userExtendPropertyDTOList)) {
      return Collections.emptyList();
    }
    return userExtendPropertyDTOList.stream()
        .map(dto -> dto.toEntity(userId))
        .collect(Collectors.toList());
  }
}

