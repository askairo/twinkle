package com.twinkle.common.domain.DTO;

import lombok.Data;

@Data
public class AccessTokenDTO {
    private String url;
    private String appId;
    private String appSecret;
}

