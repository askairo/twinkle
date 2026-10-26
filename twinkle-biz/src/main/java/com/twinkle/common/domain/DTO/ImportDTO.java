package com.twinkle.common.domain.DTO;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 导入DTO
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "导入DTO")
@ExcelIgnoreUnannotated
public class ImportDTO {

  @ExcelProperty(value = "失败原因")
  private String message;

  @JsonIgnore
  public boolean isFail() {
    return StrUtil.isNotBlank(message);
  }

  @JsonIgnore
  public boolean isSuccess() {
    return !isFail();
  }
}

