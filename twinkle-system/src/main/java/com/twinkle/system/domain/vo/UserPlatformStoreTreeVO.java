package com.twinkle.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户平台店铺VO
 *
 * @author dingsheng
 * @date 2024/11/20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "用户平台店铺树VO")
public class UserPlatformStoreTreeVO {

    @Schema(description = "用户平台店铺ID")
    private List<String> platformStoreIds;

    @Schema(description = "平台店铺树VO")
    private List<PlatformStoreTreeVO> platformStoreTreeVOS;


}

