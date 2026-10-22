package com.twinkle.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 描述: 用户扩展属性实体 sys_user_extend_property
 *
 * <p>创建日期: 2025-07-11
 *
 * @author dingsheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "sys_user_extend_property")
public class UserExtendProperty {

  @TableField(exist = false)
  public static final String TYPE_LX_ERP_USER_ID = "lxErpUserId";

  @TableField(exist = false)
  public static final String TYPE_DINGTALK_CODE = "dingtalkCode";

  /** 用户ID */
  @TableId(type = IdType.INPUT)
  private Long userId;

  /** 属性类型 */
  private String type;

  /** 属性值 */
  private String value;


}

