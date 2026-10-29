package com.twinkle.bizexample.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;

/** 供应商主表Excel白名单；ID和信用代码始终按文本写入。 */
@Data
@ExcelIgnoreUnannotated
public class BizExampleExportRow {
  @ExcelProperty(value="供应商ID",index=0) @Schema(description="精确文本ID") private String id;
  @ExcelProperty(value="供应商编号",index=1) @Schema(description="供应商编号") private String bizExampleCode;
  @ExcelProperty(value="供应商名称",index=2) @Schema(description="供应商名称") private String bizExampleName;
  @ExcelProperty(value="简称",index=3) @Schema(description="简称") private String shortName;
  @ExcelProperty(value="统一社会信用代码",index=4) @Schema(description="文本信用代码") private String creditCode;
  @ExcelProperty(value="地址",index=5) @Schema(description="地址") private String address;
  @ExcelProperty(value="准入状态",index=6) @Schema(description="状态显示文本") private String approvalStatus;
  @ExcelProperty(value="申请人",index=7) @Schema(description="申请人姓名快照") private String applicantName;
  @ExcelProperty(value="创建时间",index=8) @DateTimeFormat("yyyy-MM-dd HH:mm:ss") @Schema(description="创建时间") private Date createTime;
  @ExcelProperty(value="更新时间",index=9) @DateTimeFormat("yyyy-MM-dd HH:mm:ss") @Schema(description="更新时间") private Date updateTime;
  @ExcelProperty(value="备注",index=10) @Schema(description="备注文本，不作为公式") private String remark;
}
