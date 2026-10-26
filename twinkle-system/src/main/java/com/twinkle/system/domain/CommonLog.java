package com.twinkle.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 描述: 通用日志实体 sys_common_log
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "sys_common_log")
public class CommonLog{
  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 关键字用于模糊查询 */
  private String search;

  /** 业务模块 */
  private String bizModel;

  /** 级别 */
  private String level;

  /** 内容 */
  private String content;

  /** 异常 */
  private String exception;

  /** 更新时间 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime updateTime;

  /** 创建时间 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime createTime;


}

