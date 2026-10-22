package com.twinkle.common.domain.DTO;

import java.io.Serial;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用操作员信息 DTO.
 *
 * <p>用于在不同服务层之间传递当前操作员的身份信息.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperatorDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /** 操作员用户名 */
  private String operator;

  /** 操作员名称 */
  private String operatorName;

  /** 操作员ID */
  private Long operatorId;
}

