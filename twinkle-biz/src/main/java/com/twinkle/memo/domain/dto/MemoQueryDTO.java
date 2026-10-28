package com.twinkle.memo.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import java.util.Date;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/** 备忘列表筛选；不接收自由 SQL、排序表达式或客户端数据范围。 */
@Data
@Schema(description = "备忘查询")
public class MemoQueryDTO {
  @Size(max = 200)
  @Schema(description = "标题关键字")
  private String keyword;

  @Schema(description = "创建起始，含秒且包含边界")
  @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createdFrom;

  @Schema(description = "创建结束，含秒且包含边界")
  @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createdTo;
}
