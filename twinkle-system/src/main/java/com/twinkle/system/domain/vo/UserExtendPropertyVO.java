package com.twinkle.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述: 用户拓展属性 VO
 *
 * <p>创建日期: 2025/7/11
 *
 * @author dingsheng
 */
@Data
public class UserExtendPropertyVO {

  @Schema(description = "用户ID")
  private Long userId;

  @Schema(description = "拓展属性类型字典：sys_user_extend_property_type")
  private String type;

  @Schema(description = "拓展属性值")
  private String value;
}

