package com.twinkle.bizexample.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.twinkle.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 供应商联系人；明细身份不能跨供应商转移。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_example_contact")
public class BizExampleContact extends BaseEntity {
  @TableId(type = IdType.AUTO)
  @Schema(description = "联系人主键")
  private Long id;

  @Schema(description = "所属供应商")
  private Long bizExampleId;

  @Schema(description = "姓名")
  private String name;

  @Schema(description = "电话")
  private String phone;

  @Schema(description = "邮箱")
  private String email;

  @Schema(description = "职务")
  private String position;

  @Schema(description = "显示顺序")
  private Integer orderNum;

  @Schema(description = "是否主联系人，最多一位")
  private Boolean primaryContact;
}
