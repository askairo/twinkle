package com.twinkle.bizexample.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.twinkle.common.annotation.field.FieldPermission;
import com.twinkle.common.annotation.field.OwnerUser;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;

/** 业务功能示例主表Excel白名单；ID和信用代码始终按文本写入。creditCode/address 走注解字段权限路径。 */
@Data
@ExcelIgnoreUnannotated
public class BizExampleExportRow {
  @ExcelProperty(value = "单据ID", index = 0)
  @Schema(description = "精确文本ID")
  private String id;

  @ExcelProperty(value = "单据编号", index = 1)
  @Schema(description = "单据编号")
  private String bizExampleCode;

  @ExcelProperty(value = "名称", index = 2)
  @Schema(description = "名称")
  private String bizExampleName;

  @ExcelProperty(value = "简称", index = 3)
  @Schema(description = "简称")
  private String shortName;

  @FieldPermission("bizExample:creditCode")
  @ExcelProperty(value = "统一社会信用代码", index = 4)
  @Schema(description = "文本信用代码（字段权限）")
  private String creditCode;

  @FieldPermission("bizExample:address")
  @ExcelProperty(value = "地址", index = 5)
  @Schema(description = "地址（字段权限）")
  private String address;

  @ExcelProperty(value = "状态", index = 6)
  @Schema(description = "状态显示文本")
  private String approvalStatus;

  @ExcelProperty(value = "申请人", index = 7)
  @Schema(description = "申请人姓名快照")
  private String applicantName;

  @OwnerUser
  @Schema(description = "申请人ID，导出不写列，供字段权限所属人旁路")
  private String applicantId;

  @ExcelProperty(value = "创建时间", index = 8)
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建时间")
  private Date createTime;

  @ExcelProperty(value = "更新时间", index = 9)
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
  @Schema(description = "更新时间")
  private Date updateTime;

  @ExcelProperty(value = "备注", index = 10)
  @Schema(description = "备注文本，不作为公式")
  private String remark;
}
