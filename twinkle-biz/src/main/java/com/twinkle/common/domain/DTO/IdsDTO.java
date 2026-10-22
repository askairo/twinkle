package com.twinkle.common.domain.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 通用批量id操作 DTO
 *
 * <p>创建日期: 2025/06/18
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "通用批量id操作 DTO")
public class IdsDTO {

  @NotEmpty(message = "ids 必填")
  @Schema(description = "ids")
  private List<Long> ids;
}

