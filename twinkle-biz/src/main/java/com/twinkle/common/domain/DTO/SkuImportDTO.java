package com.twinkle.common.domain.DTO;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: sku导入 DTO
 *
 * <p>创建日期: 2025-12-24
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "sku导入 DTO")
public class SkuImportDTO {

  @ExcelProperty(value = "商品SKU*")
  private String sku;
}

