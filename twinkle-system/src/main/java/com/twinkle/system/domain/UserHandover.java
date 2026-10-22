package com.twinkle.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.twinkle.common.core.domain.BaseEntity;

/**
 * 描述: 用户交接记录实体 sys_user_handover
 *
 * <p>创建日期: 2025-08-20
 *
 * @author dingsheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "sys_user_handover")
public class UserHandover extends BaseEntity {

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 交接人ID */
  private Long handoverFrom;

  /** 接收人ID */
  private Long handoverTo;


}

