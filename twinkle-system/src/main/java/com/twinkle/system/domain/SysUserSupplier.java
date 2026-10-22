package com.twinkle.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.twinkle.common.core.domain.BaseEntity;

/**
 * 描述: 用户账号与供应商映射实体 sys_user_supplier
 *
 * <p>创建日期: 2025-01-22
 *
 * @author dingsheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "sys_user_supplier")
public class SysUserSupplier extends BaseEntity {

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long userId;

  /** 用户账号 */
  private Long userName;

  /** 供应商编号 */
  private String supplierCode;

  /** 供应商简称 */
  private String supplierName;

  /** 公司性质具体值见字典srm_supplier_nature */
  private String supplierNature;


}

