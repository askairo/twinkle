package com.twinkle.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 请求记录 QueryDTO
 * 
 * @author jackyfan
 * @date 2024-11-05
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "请求记录")
public class RequestRecordQueryDTO {


    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;


    /** 功能编码 */
    @Schema(description = "功能编码")
    private String functionCode;


    /** 源系统 */
    @Schema(description = "源系统")
    private String sourceSystem;


    /** 目标系统 */
    @Schema(description = "目标系统")
    private String targetSystem;


    /** 状态 */
    @Schema(description = "状态")
    private Integer status;


    /** 请求数据 */
    @Schema(description = "请求数据")
    private String data;


    /** 返回结果 */
    @Schema(description = "返回结果")
    private String result;


    /** 请求链路id */
    @Schema(description = "请求链路id")
    private String requestId;


    /** 当前记录起始索引 */
    @Schema(description = "当前记录起始索引")
    public String pageNum;


    /** 每页显示记录数 */
    @Schema(description = "每页显示记录数")
    public String pageSize;


    /** 排序列 */
    @Schema(description = "排序字段")
    public String orderByColumn;


    /** 排序的方向 "desc" 或者 "asc" */
    @Schema(description = "排序的方向(asc-顺序 desc-倒序 默认asc)")
    public String isAsc;

}

