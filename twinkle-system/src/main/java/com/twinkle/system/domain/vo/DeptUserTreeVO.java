package com.twinkle.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class DeptUserTreeVO {

    /**
     * 部门ID
     */
    @Schema(description = "部门ID")
    private Long value;

    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    private String label;


    @Schema(description = "部门所属用户")
    private List<UserVO> userList;

    /** 子节点 */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Schema(description = "子部门")
    private List<DeptUserTreeVO> children;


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

