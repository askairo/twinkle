package com.twinkle.common.domain.DTO;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 同步记录 DTO
 *
 * <p>创建日期: 2025-03-07
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "同步记录")
public class SynRecordBizDataDTO {

  /** 业务ID关联业务主键 */
  @NotNull(message = "业务ID关联业务主键 必填")
  @Schema(description = "业务ID关联业务主键", required = true)
  private Long bizId;

  /** 序列化业务对象 */
  @NotEmpty(message = "序列化业务对象")
  @Schema(description = "序列化业务对象")
  private String serializedBizObject;
}

