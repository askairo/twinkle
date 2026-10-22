package com.twinkle.system.domain.dto;

import com.twinkle.system.domain.EmailSendRecord;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * 描述: 邮件发送记录 DTO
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
public class EmailSendRecordDTO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @NotNull(message = "业务ID关联业务主键 必填")
  @Schema(description = "业务ID关联业务主键", required = true)
  private Long bizId;

  /** 业务模块跟实体表名一样，字典：biz_model */
  @NotBlank(message = "业务模块跟实体表名一样，字典：biz_model 必填")
  @Schema(description = "业务模块跟实体表名一样，字典：biz_model", required = true)
  private String bizModel;

  /** 主题 */
  @NotBlank(message = "主题 必填")
  @Schema(description = "主题", required = true)
  private String subject;

  /** 内容 */
  @Schema(description = "内容")
  private String content;

  /** 发件人 */
  @NotBlank(message = "发件人 必填")
  @Schema(description = "发件人", required = true)
  private String sender;

  /** 收件人 */
  @NotBlank(message = "收件人 必填")
  @Schema(description = "收件人", required = true)
  private String recipient;

  /** 抄送人 */
  @Schema(description = "抄送人")
  private String cc;

  /** 密送人 */
  @Schema(description = "密送人")
  private String bcc;

  /** 状态0：失败 1：成功 */
  @NotNull(message = "状态0：失败 1：成功 必填")
  @Schema(description = "状态0：失败 1：成功", required = true)
  private Integer status;

  /** 错误信息 */
  @Schema(description = "错误信息")
  private String errorMsg;

  /** 备注 */
  @Schema(description = "备注")
  private String remark;

  /**
   * DTO TO Entity
   *
   * @return EmailSendRecord
   */
  public EmailSendRecord toEntity() {
    EmailSendRecord emailSendRecord = new EmailSendRecord();
    BeanUtils.copyProperties(this, emailSendRecord);
    return emailSendRecord;
  }
}

