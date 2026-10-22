package com.twinkle.activiti.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回滚 DTO
 *
 * @author dingsheng
 * @date 2024/10/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "回滚参数", description = "用于管理员操作回滚的传参。")
public class RollbackDTO {

  /** 流程实例ID */
  @Schema(description = "流程实例ID", required = true)
  @NotBlank(message = "流程实例ID必填")
  private String processInstanceId;

  /** 回退节点Key */
  @Schema(description = "回退节点Key", required = true)
  @NotBlank(message = "回退节点Key必填")
  private String toTaskDefinitionKey;
}

