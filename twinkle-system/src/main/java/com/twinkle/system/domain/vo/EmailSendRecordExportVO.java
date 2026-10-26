package com.twinkle.system.domain.vo;

import com.twinkle.common.annotation.DictKey;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.twinkle.common.utils.easyexcel.converter.DictConverter;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * 描述: 邮件发送记录 ExportVO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "邮件发送记录导出")
@ExcelIgnoreUnannotated
public class EmailSendRecordExportVO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @ExcelProperty("业务ID关联业务主键*")
  @Schema(description = "业务ID关联业务主键")
  private Long bizId;

  /** 业务模块跟实体表名一样，字典：biz_model */
  @ExcelProperty(value = "业务模块跟实体表名一样，*", converter = DictConverter.class)
  @DictKey(type = "biz_model")
  @Schema(description = "业务模块跟实体表名一样，字典：biz_model")
  private String bizModel;

  /** 主题 */
  @ExcelProperty("主题*")
  @Schema(description = "主题")
  private String subject;

  /** 内容 */
  @ExcelProperty("内容")
  @Schema(description = "内容")
  private String content;

  /** 发件人 */
  @ExcelProperty("发件人*")
  @Schema(description = "发件人")
  private String sender;

  /** 收件人 */
  @ExcelProperty("收件人*")
  @Schema(description = "收件人")
  private String recipient;

  /** 抄送人 */
  @ExcelProperty("抄送人")
  @Schema(description = "抄送人")
  private String cc;

  /** 密送人 */
  @ExcelProperty("密送人")
  @Schema(description = "密送人")
  private String bcc;

  /** 状态0：失败 1：成功 */
  @ExcelProperty("状态0：失败 1：成功*")
  @Schema(description = "状态0：失败 1：成功")
  private Integer status;

  /** 错误信息 */
  @ExcelProperty("错误信息")
  @Schema(description = "错误信息")
  private String errorMsg;

}

