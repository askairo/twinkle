package com.twinkle.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 部门用户树返回体
 *
 * @author dingsheng
 * @date 2024/6/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "部门-用户")
public class NewDeptUserTreeVO {


    @Schema(description = "id")
    private Long value;

    @Schema(description = "名称")
    private String label;

    @Schema(description = "数据类型 0-部门 1-用户")
    private Integer dataType;

    @Schema(description = "部门所属用户")
    private List<NewDeptUserTreeVO.UserVO> userList;

    @Schema(description = "子信息")
    private List<NewDeptUserTreeVO> children;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(title = "用户")
    public static class UserVO {
        /**
         * 用户id
         */
        @Schema(description = "用户id")
        private Long value;
        /**
         * 用户名称
         */
        @Schema(description = "用户名称")
        private String label;
    }

}

