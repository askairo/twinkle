package com.twinkle.common.utils.easyexcel.converter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URL;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 描述: easyExcel 图片URL转图片转换器
 *
 * @author dingsheng
 */
public class ImageUrlConverter implements Converter<String> {

  private static final Logger log = LoggerFactory.getLogger(ImageUrlConverter.class);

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

    try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      URL url = new URL(value);
      BufferedImage bufferedImage = ImageIO.read(url);
      if (bufferedImage == null) {
        log.warn("无法从URL读取图片, URL可能无效或无法访问: {}", value);
        return new WriteCellData<>(value); // 返回原始URL
      }

      String imageType = getImageType(value);
      ImageIO.write(bufferedImage, imageType, outputStream);
      byte[] imageBytes = outputStream.toByteArray();

      return new WriteCellData<>(imageBytes);
    } catch (Exception e) {
      log.error("转换图片URL时出错: {}", value, e);
      // 发生错误时返回原始URL
      return new WriteCellData<>(value);
    }
  }

  /**
   * 根据URL获取图片格式, 默认为png.
   *
   * @param urlString 图片URL
   * @return 图片文件类型
   */
  private static String getImageType(String urlString) {
    if (StrUtil.isNotEmpty(urlString)) {
      String lowerCaseUrl = urlString.toLowerCase();
      int lastDotIndex = lowerCaseUrl.lastIndexOf('.');
      if (lastDotIndex != -1 && lastDotIndex < lowerCaseUrl.length() - 1) {
        String extension = lowerCaseUrl.substring(lastDotIndex + 1);
        switch (extension) {
          case "jpeg":
          case "jpg":
            return "jpeg";
          case "gif":
            return "gif";
          case "bmp":
            return "bmp";
          case "webp":
            // 注意: Java的ImageIO可能需要额外的插件才能支持webp格式
            return "webp";
          case "png":
            return "png";
          default:
            log.warn("不支持的图片格式: {}, 将默认使用png.", extension);
            break;
        }
      }
    }
    return "png";
  }
}

