package com.twinkle.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.twinkle.common.annotation.Excel;


/**
 * 请求记录 ImportDTO
 * 
 * @author jackyfan
 * @date 2024-11-05
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "请求记录导入")
public class RequestRecordImportDTO {


    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;


    /** 功能编码 */
    @Excel(name = "功能编码*")
    @Schema(description = "功能编码", required = true)
    private String functionCode;


    /** 源系统 */
    @Excel(name = "源系统*")
    @Schema(description = "源系统", required = true)
    private String sourceSystem;


    /** 目标系统 */
    @Excel(name = "目标系统*")
    @Schema(description = "目标系统", required = true)
    private String targetSystem;


    /** 状态 */
    @Excel(name = "状态*")
    @Schema(description = "状态", required = true)
    private Integer status;


    /** 请求数据 */
    @Excel(name = "请求数据")
    @Schema(description = "请求数据")
    private String data;


    /** 返回结果 */
    @Excel(name = "返回结果*")
    @Schema(description = "返回结果", required = true)
    private String result;


    /** 请求链路id */
    @Excel(name = "请求链路id")
    @Schema(description = "请求链路id")
    private String requestId;


    /** 备注 */
    @Excel(name = "备注")
    @Schema(description = "备注")
    private String remark;


}

