package com.twinkle.common.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.twinkle.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 描述: 报告任务实体 biz_report_task
 *
 * <p>创建日期: 2025-11-28
 *
 * @author dingsheng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "biz_report_task")
public class ReportTask extends BaseEntity {

  @TableField(exist = false)
  public static final String BIZ_MODEL = "biz_report_task";

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 报告编号 */
  private String reportNum;

  /** 报告名称 */
  private String reportName;

  /** 业务模块 */
  private String bizModel;

  /** 状态 */
  private String status;

  /** 文件ID */
  private String fileId;

  /** 文件名 */
  private String fileName;

  /** 文件类型 */
  private String fileType;

  /** 耗时 */
  private Long tc;
}

