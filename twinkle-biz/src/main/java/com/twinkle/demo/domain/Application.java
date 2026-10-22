package com.twinkle.demo.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.twinkle.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** Twinkle 通用申请示例；业务状态与流程引擎状态分离。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_application")
public class Application extends BaseEntity {
  @TableId(type = IdType.AUTO) private Long id;
  private String title;
  private String content;
  private String status;
  private Long applicantId;
  private String reviewer;
  private String approver;
  private Boolean skipReview;
}
