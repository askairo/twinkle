package com.twinkle.activiti.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

/**
 * 通用批量审批请求：逐条走既有单条审批入口，由服务端用独立事务处理。
 *
 * @author twinkle
 */
@Data
@Schema(title = "批量审批", description = "选中多项后一次提交；每条独立事务，部分失败不影响其余。")
public class BatchApprovalDTO {
  @Schema(description = "待审批项，单次最多50条", requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty(message = "请至少选择一条待审批记录")
  @Size(max = 50, message = "单次批量最多50条")
  @Valid
  private List<ApprovalInfo2DTO> items;
}
