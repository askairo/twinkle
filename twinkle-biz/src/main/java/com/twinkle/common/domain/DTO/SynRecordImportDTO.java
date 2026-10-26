package com.twinkle.common.domain.DTO;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * 描述: 同步记录 ImportDTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "同步记录导入")
@ExcelIgnoreUnannotated
public class SynRecordImportDTO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @ExcelProperty("业务ID关联业务主键*")
  @Schema(description = "业务ID关联业务主键", required = true)
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @ExcelProperty("业务模块跟实体表名一样*")
  @Schema(description = "业务模块跟实体表名一样", required = true)
  private String bizModel;

  /** 目标系统 */
  @ExcelProperty("目标系统*")
  @Schema(description = "目标系统", required = true)
  private String targetSystem;

  /** 操作类型add：新增，update：修改 */
  @ExcelProperty("操作类型add：新增，update：修改*")
  @Schema(description = "操作类型add：新增，update：修改", required = true)
  private String operateType;

  /** 状态0：待同步 1：同步成功 3：同步中 9：同步失败 */
  @ExcelProperty("状态0：待同步 1：同步成功 3：同步中 9：同步失败*")
  @Schema(description = "状态0：待同步 1：同步成功 3：同步中 9：同步失败", required = true)
  private Integer status;

  /** 同步数据 */
  @ExcelProperty("同步数据*")
  @Schema(description = "同步数据", required = true)
  private String data;

  /** 返回结果 */
  @ExcelProperty("返回结果")
  @Schema(description = "返回结果")
  private String result;

  /** 同步次数默认值：0 */
  @ExcelProperty("同步次数默认值：0")
  @Schema(description = "同步次数默认值：0")
  private Long synTimes;

  /** 备注 */
  @ExcelProperty("备注")
  @Schema(description = "备注")
  private String remark;

}

