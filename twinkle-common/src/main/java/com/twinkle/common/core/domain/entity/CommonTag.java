package com.twinkle.common.core.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.twinkle.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 描述: 标签实体 biz_common_tag
 *
 * <p>创建日期: 2025-08-28
 *
 * @author dingsheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "biz_common_tag")
public class CommonTag extends BaseEntity {

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 业务ID关联业务主键 */
  private Long bizId;

  private String bizKey;

  /** 业务模块跟实体表名一样 */
  private String bizModel;

  /** 业务属性跟实体属性名一样 */
  private String bizColumn;

  /** 标签字典：biz_tag */
  private String tag;
}

