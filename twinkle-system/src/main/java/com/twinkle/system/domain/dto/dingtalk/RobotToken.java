package com.twinkle.system.domain.dto.dingtalk;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RobotToken {
    /**
     * 用户授权码
     */
    private String accessToken;
    /**
     * 秘钥
     */
    private String secret;
}

