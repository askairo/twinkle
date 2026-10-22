package com.twinkle.common.domain.DTO;

import lombok.Data;

@Data
public class RefreshTokenDTO {
    private String url;
    private String appId;
    private String refreshToken;
    private String appSecret;
}

