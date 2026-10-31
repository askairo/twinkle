package com.twinkle.bizexample.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.twinkle.common.annotation.LogField;
import com.twinkle.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 业务功能示例资料；业务生命周期不替代引擎历史。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_example")
public class BizExample extends BaseEntity {
  public static final String BIZ_MODEL = "biz_example";

  @TableId(type = IdType.AUTO)
  @Schema(description = "供应商主键")
  private Long id;

  @LogField(name = "编号", isBizId = true)
  @Schema(description = "服务端生成的唯一编号")
  private String bizExampleCode;

  @LogField(name = "名称")
  @Schema(description = "供应商名称，同名提示但不阻断")
  private String bizExampleName;

  @Schema(description = "供应商简称")
  private String shortName;

  @Schema(description = "统一社会信用代码，可空，未删除记录有值唯一")
  private String creditCode;

  @Schema(description = "地址")
  private String address;

  @LogField(name = "审批状态", dictType = "twinkle_biz_example_status")
  @Schema(description = "draft/in_review/returned/approved")
  private String approvalStatus;

  @Schema(description = "服务器认证的申请人")
  private Long applicantId;

  @Schema(description = "申请人姓名快照")
  private String applicantName;

  @Schema(description = "并发资料版本")
  private Long revision;

  @Schema(description = "创建请求幂等键，不作为资料编辑字段")
  private String createRequestKey;

  @Schema(description = "规范化创建内容及提交意图摘要，不保存原始请求正文")
  private String createRequestHash;
}
