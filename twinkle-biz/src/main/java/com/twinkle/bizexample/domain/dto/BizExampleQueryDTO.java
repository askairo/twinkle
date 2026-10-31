package com.twinkle.bizexample.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import java.util.Date;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/** 列表查询边界，不接收客户端数据范围或SQL。 */
@Data
public class BizExampleQueryDTO {
  @Schema(description = "Personal todo action approve/resubmit; always server-bound to the caller")
  private String todo;

  @Schema(description = "ERP-style person filter, only current user accepted with todo")
  private java.util.List<Long> personParam;

  @Size(max = 200)
  @Schema(description = "名称、编号或信用代码搜索")
  private String keyword;

  @Size(max = 30)
  @Schema(description = "业务状态，可空")
  private String status;

  @Schema(description = "创建起始，含秒且包含边界")
  @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createdFrom;

  @Schema(description = "创建结束，含秒且包含边界")
  @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createdTo;
}
