package com.twinkle.bizexample.domain.vo;

import com.twinkle.common.annotation.field.JsonFieldPermission;
import com.twinkle.common.annotation.field.OwnerUser;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import java.util.List;

/** 长整型ID以字符串输出，避免JavaScript精度损失。字段权限：creditCode/address 走序列化路径。 */
public record BizExampleVO(
    @Schema(description = "业务单据ID字符串") String id,
    @Schema(description = "业务单据编号") String bizExampleCode,
    @Schema(description = "业务单据名称") String bizExampleName,
    @Schema(description = "简称") String shortName,
    @JsonFieldPermission("bizExample:creditCode") @Schema(description = "统一社会信用代码（字段权限）")
        String creditCode,
    @JsonFieldPermission("bizExample:address") @Schema(description = "地址（字段权限）") String address,
    @Schema(description = "业务状态") String approvalStatus,
    @OwnerUser @Schema(description = "申请人ID字符串") String applicantId,
    @Schema(description = "申请人姓名快照") String applicantName,
    @Schema(description = "备注") String remark,
    @Schema(description = "资料版本") Long revision,
    @Schema(description = "创建时间") Date createTime,
    @Schema(description = "修改时间") Date updateTime,
    @Schema(description = "联系人，列表中不展开") List<ContactVO> contacts,
    @Schema(description = "资质附件，列表中不展开") List<BizExampleAttachmentVO> qualifications) {
  /** 联系人只读视图。 */
  public record ContactVO(
      @Schema(description = "联系人ID字符串") String id,
      @Schema(description = "姓名") String name,
      @Schema(description = "电话") String phone,
      @Schema(description = "邮箱") String email,
      @Schema(description = "职务") String position,
      @Schema(description = "是否主联系人") boolean primaryContact) {}
}
