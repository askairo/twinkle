package com.twinkle.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 描述: 角色字段权限实体 sys_role_column
 *
 * <p>创建日期: 2025-05-19
 *
 * @author dingsheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "sys_role_column")
public class SysRoleColumn {

  /** 角色ID */
  private Long roleId;

  /** 字段选线key */
  private String permissionColumn;
}

