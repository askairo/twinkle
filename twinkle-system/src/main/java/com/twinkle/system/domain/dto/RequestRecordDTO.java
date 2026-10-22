package com.twinkle.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 请求记录 DTO
 * 
 * @author jackyfan
 * @date 2024-11-05
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "请求记录")
public class RequestRecordDTO {


    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;


    /** 功能编码 */
    @NotBlank(message = "功能编码 必填")
    @Schema(description = "功能编码", required = true)
    private String functionCode;


    /** 源系统 */
    @NotBlank(message = "源系统 必填")
    @Schema(description = "源系统", required = true)
    private String sourceSystem;


    /** 目标系统 */
    @NotBlank(message = "目标系统 必填")
    @Schema(description = "目标系统", required = true)
    private String targetSystem;


    /** 状态 */
    @NotNull(message = "状态 必填")
    @Schema(description = "状态", required = true)
    private Integer status;


    /** 请求数据 */
    @Schema(description = "请求数据")
    private String data;


    /** 返回结果 */
    @NotBlank(message = "返回结果 必填")
    @Schema(description = "返回结果", required = true)
    private String result;


    /** 请求链路id */
    @Schema(description = "请求链路id")
    private String requestId;


    /** 备注 */
    @Schema(description = "备注")
    private String remark;


}

