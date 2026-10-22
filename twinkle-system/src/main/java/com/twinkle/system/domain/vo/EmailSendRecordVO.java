package com.twinkle.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 描述: 邮件发送记录 VO
 *
 * <p>创建日期: 2025-07-09
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "邮件发送记录")
public class EmailSendRecordVO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @Schema(description = "业务ID关联业务主键")
  private Long bizId;

  /** 业务模块跟实体表名一样，字典：biz_model */
  @Schema(description = "业务模块跟实体表名一样，字典：biz_model")
  private String bizModel;

  /** 主题 */
  @Schema(description = "主题")
  private String subject;

  /** 内容 */
  @Schema(description = "内容")
  private String content;

  /** 发件人 */
  @Schema(description = "发件人")
  private String sender;

  /** 收件人 */
  @Schema(description = "收件人")
  private String recipient;

  /** 抄送人 */
  @Schema(description = "抄送人")
  private String cc;

  /** 密送人 */
  @Schema(description = "密送人")
  private String bcc;

  /** 状态0：失败 1：成功 */
  @Schema(description = "状态0：失败1：成功")
  private Integer status;

  /** 错误信息 */
  @Schema(description = "错误信息")
  private String errorMsg;

  /** 申请时间 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建时间")
  private LocalDateTime createTime;

  /** 创建人 */
  @Schema(description = "创建人")
  private String createName;

}

