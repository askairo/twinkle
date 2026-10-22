package com.twinkle.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 多平台店铺信息 VO
 * 
 * @author dingsheng
 * @date 2024-11-04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "多平台店铺信息")
public class SysPlatformStoreInfoVO {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 店铺币种 */
    @Schema(description = "店铺币种")
    private String currency;

    /** 平台code */
    @Schema(description = "平台code")
    private String platformCode;

    /** 平台名称 */
    @Schema(description = "平台名称")
    private String platformName;

    /** 店铺id对应获取亚马逊店铺接口sid */
    @Schema(description = "店铺id对应获取亚马逊店铺接口sid")
    private String sid;

    /** 店铺ID1108413237731xxxx */
    @Schema(description = "店铺ID1108413237731xxxx")
    private String storeId;

    /** 平台名称 */
    @Schema(description = "平台名称")
    private String storeName;

    /** 店铺同步状态1 启用,0 停用 */
    @Schema(description = "店铺同步状态1 启用,0 停用")
    private Integer isSync;

    /** 店铺授权状态1 正常授权,0 授权失败 */
    @Schema(description = "店铺授权状态1 正常授权,0 授权失败")
    private Integer status;


}

