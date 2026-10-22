package com.twinkle.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 平台店铺树VO
 *
 * @author dingsheng
 * @date 2024/11/20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "平台店铺树VO")
public class PlatformStoreTreeVO {

    @Schema(description = "id")
    private String value;

    @Schema(description = "名称")
    private String label;

    @Schema(description = "数据类型 0-平台 1-店铺")
    private Integer dataType;

    @Schema(description = "子信息")
    private List<PlatformStoreTreeVO> children;


}

