package com.twinkle.common.domain.DTO;

import java.util.Map;
import lombok.Data;

@Data
public class MockDTO {
  private String url;
  private Map<String, Object> params;
}
