package com.twinkle.demo.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.twinkle.common.annotation.LogField;
import com.twinkle.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** Twinkle 通用申请示例；业务状态与流程引擎状态分离。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_application")
public class Application extends BaseEntity {
  @TableId(type = IdType.AUTO) private Long id;
  @LogField(name = "标题") private String title;
  @LogField(name = "说明") private String content;
  @LogField(name = "状态", dictType = "twinkle_application_status") private String status;
  private Long applicantId;
  private String reviewer;
  private String approver;
  private Boolean skipReview;
  @io.swagger.v3.oas.annotations.media.Schema(description = "初审方式 single/all/any") private String reviewMode;
  @io.swagger.v3.oas.annotations.media.Schema(description = "最终审批方式 single/all/any") private String approvalMode;
  @io.swagger.v3.oas.annotations.media.Schema(description = "初审账号列表JSON，业务输入快照") private String reviewerList;
  @io.swagger.v3.oas.annotations.media.Schema(description = "最终审批账号列表JSON，业务输入快照") private String approverList;
}
