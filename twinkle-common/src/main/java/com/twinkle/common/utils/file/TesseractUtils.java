package com.twinkle.common.utils.file;

import java.awt.image.BufferedImage;
import java.io.File;
import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

public class TesseractUtils {
  // 开发环境需要改成本地
  private static final String LOCAL_TESSDATA_PATH =
      "E:\\workspace\\ocr\\tessdata"; // "/home/work/tessdata";
  private static final String TESSDATA_PATH = "/home/work/tessdata";
  private static final String LANGUAGE = "eng";
  private static volatile Tesseract tesseract;

  public static String ocr(BufferedImage bi) throws TesseractException {
    return getTesseract().doOCR(bi);
  }

  public static String ocr(File file) throws TesseractException {
    return getTesseract().doOCR(file);
  }

  private static Tesseract getTesseract() {
    if (tesseract == null) {
      synchronized (Tesseract.class) {
        if (tesseract == null) {
          tesseract = new Tesseract();
          tesseract.setDatapath(TESSDATA_PATH);
          tesseract.setLanguage(LANGUAGE);
          tesseract.setPageSegMode(ITessAPI.TessPageSegMode.PSM_SINGLE_BLOCK);
        }
      }
    }
    return tesseract;
  }
}
