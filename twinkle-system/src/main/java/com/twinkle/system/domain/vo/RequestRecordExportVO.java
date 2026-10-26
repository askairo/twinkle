package com.twinkle.system.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * 请求记录 ExportVO
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "请求记录导出")
@ExcelIgnoreUnannotated
public class RequestRecordExportVO {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 功能编码 */
    @ExcelProperty("功能编码*")
    @Schema(description = "功能编码")
    private String functionCode;

    /** 源系统 */
    @ExcelProperty("源系统*")
    @Schema(description = "源系统")
    private String sourceSystem;

    /** 目标系统 */
    @ExcelProperty("目标系统*")
    @Schema(description = "目标系统")
    private String targetSystem;

    /** 状态 */
    @ExcelProperty("状态*")
    @Schema(description = "状态")
    private Integer status;

    /** 请求数据 */
    @ExcelProperty("请求数据")
    @Schema(description = "请求数据")
    private String data;

    /** 返回结果 */
    @ExcelProperty("返回结果*")
    @Schema(description = "返回结果")
    private String result;

    /** 请求链路id */
    @ExcelProperty("请求链路id")
    @Schema(description = "请求链路id")
    private String requestId;


}

