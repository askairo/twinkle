package com.twinkle.common.utils;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.font.FontProvider;
import freemarker.template.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class FreeMarkerUtil {

  private static final Configuration CONFIGURATION = createConfiguration();

  private static Configuration createConfiguration() {
    Configuration configuration = new Configuration(Configuration.VERSION_2_3_30);
    configuration.setDefaultEncoding(StandardCharsets.UTF_8.name());
    return configuration;
  }

  /**
   * 加载HTML内容并合并数据模型
   *
   * @param content HTML内容
   * @param data 数据
   * @return 合并后的HTML内容
   * @throws IOException 如果无法读取模板文件
   * @throws TemplateException 如果发生模板解析错误
   */
  public static String processTemplate(String content, Object data)
      throws IOException, TemplateException {
    Template template = new Template("inline-template", new StringReader(content), CONFIGURATION);
    StringWriter stringWriter = new StringWriter();
    template.process(data, stringWriter);
    return stringWriter.toString();
  }

  public static void generatePDF(final String htmlContent, final OutputStream outputStream)
      throws IOException {

    try (PdfWriter pdfWriter = new PdfWriter(outputStream);
        PdfDocument pdfDocument = new PdfDocument(pdfWriter); ) {
      // 设置为A4大小
      pdfDocument.setDefaultPageSize(PageSize.A4);
      // 添加水印
      // pdfDocument.addEventHandler(PdfDocumentEvent.END_PAGE, new
      // WaterMarkEventHandler(waterMark));
      // 添加中文字体支持
      ConverterProperties properties = new ConverterProperties();
      FontProvider fontProvider = new FontProvider();
      PdfFont sysFont = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H");
      fontProvider.addFont(sysFont.getFontProgram(), "UniGB-UCS2-H");
      PdfFont msjh = PdfFontFactory.createFont("fonts/msjh.ttc,0", PdfEncodings.IDENTITY_H);
      PdfFont msjhl = PdfFontFactory.createFont("fonts/msjhl.ttc,0", PdfEncodings.IDENTITY_H);
      PdfFont msjhbd = PdfFontFactory.createFont("fonts/msjhbd.ttc,0", PdfEncodings.IDENTITY_H);
      PdfFont simsun = PdfFontFactory.createFont("fonts/simsun.ttc,0", PdfEncodings.IDENTITY_H);
      fontProvider.addFont(msjh.getFontProgram(), PdfEncodings.IDENTITY_H);
      fontProvider.addFont(msjhl.getFontProgram(), PdfEncodings.IDENTITY_H);
      fontProvider.addFont(msjhbd.getFontProgram(), PdfEncodings.IDENTITY_H);
      fontProvider.addFont(simsun.getFontProgram(), PdfEncodings.IDENTITY_H);
      // 添加自定义字体，例如微软雅黑
      /*if (StrUtil.isNotBlank(fontPath)){
          PdfFont microsoft = PdfFontFactory.createFont(fontPath, PdfEncodings.IDENTITY_H, false);
          fontProvider.addFont(microsoft.getFontProgram(), PdfEncodings.IDENTITY_H);
      }*/
      properties.setFontProvider(fontProvider);
      HtmlConverter.convertToPdf(htmlContent, pdfDocument, properties);
    }
  }
}
