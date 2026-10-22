package com.twinkle.common.utils.easyexcel.converter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.twinkle.common.utils.file.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 描述: easyExcel 图片id转图片转换器
 *
 * <p>根据fileId,从OSS中获取图片
 *
 * @author dingsheng
 */
public class ImageIdOriginalConverter implements Converter<String> {

  private static final Logger log = LoggerFactory.getLogger(ImageIdOriginalConverter.class);
  public static final String IMAGE_PROCESS ="";

  @Override
  public Class<?> supportJavaTypeKey() {
    return String.class;
  }

  @Override
  public CellDataTypeEnum supportExcelTypeKey() {
    return CellDataTypeEnum.STRING;
  }

  @Override
  public WriteCellData<?> convertToExcelData(
      String value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
    if (StrUtil.isEmpty(value)) {
      return new WriteCellData<>("");
    }
    try {
      byte[] imageBytes = FileUtils.getFromOss(value);
      return new WriteCellData<>(imageBytes);
    } catch (Exception e) {
      log.warn("从OSS获取图片出错: {}", value, e);
      // 发生错误时返回原始fileId
      return new WriteCellData<>(value);
    }
  }
}

