package com.twinkle.common.core.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author dingsheng
 * @date 2024/7/2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SysUserDeptDTO {


    /**
     * userId
     */
    private Long userId;

    /**
     * 用户账号
     */
    private String userName;

    /**
     * 用户昵称
     */
    private String nickName;


    /**
     * 部门ID
     */
    private Long deptId;


    /**
     * 部门名称
     */
    private String deptName;
}

