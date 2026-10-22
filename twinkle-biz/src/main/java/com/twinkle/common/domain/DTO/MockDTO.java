package com.twinkle.common.domain.DTO;

import lombok.Data;

import java.util.Map;
@Data
public class MockDTO {
    private String url;
    private Map<String, Object> params;

}

