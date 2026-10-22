package com.twinkle.common.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.twinkle.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 描述: 同步记录实体 biz_syn_record
 *
 * <p>创建日期: 2025-03-07
 *
 * @author dingsheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "biz_syn_record")
public class SynRecord extends BaseEntity {

  @TableField(exist = false)
  public static final String SYN_TIMES_LIMIT_KEY = "syn_times_limit";

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 业务ID关联业务主键 */
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  private String bizModel;

  /** 业务对象 */
  private String serializedBizObject;

  /** 目标系统 */
  private String targetSystem;

  /** api地址 */
  private String apiPath;

  /** 操作类型add：新增，update：修改 */
  private Integer operateType;

  /** 状态 0：待同步 1：同步成功 3：同步中 9：同步失败 */
  private Integer status;

  /** 同步数据 */
  private String data;

  /** 返回结果 */
  private String result;

  /** 返回消息 */
  private String msg;

  /** 同步次数默认值：0 */
  private Long synTimes;
}

