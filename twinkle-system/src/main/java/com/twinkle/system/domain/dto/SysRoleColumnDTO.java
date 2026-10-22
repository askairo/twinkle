package com.twinkle.system.domain.dto;

import cn.hutool.core.collection.CollectionUtil;
import com.twinkle.system.domain.SysRoleColumn;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 角色字段权限 DTO
 *
 * <p>创建日期: 2025-05-19
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "角色字段权限")
public class SysRoleColumnDTO {

  /** 角色ID */
  @NotNull(message = "角色ID 必填")
  @Schema(description = "角色ID", required = true)
  private Long roleId;

  /** 字段选线key */
  @Schema(description = "字段权限key", required = true)
  private List<String> columns;

  public List<SysRoleColumn> toEntity() {
    if(CollectionUtil.isEmpty(columns)){
      return Collections.emptyList();
    }

    return columns.stream()
        .map(column -> new SysRoleColumn(roleId, column))
        .collect(Collectors.toList());
  }
}

