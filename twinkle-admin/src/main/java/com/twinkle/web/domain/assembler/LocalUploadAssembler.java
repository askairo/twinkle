package com.twinkle.web.domain.assembler;

import com.twinkle.common.constant.HttpStatus;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.file.FileUtils;
import com.twinkle.web.domain.vo.LocalUploadResponse;
import com.twinkle.web.domain.vo.LocalUploadsResponse;
import java.util.List;

/** 本地上传展示映射，不写文件、不创建URL或改变访问策略。 */
public final class LocalUploadAssembler {
  /** 不允许实例化。 */
  private LocalUploadAssembler() {}

  /**
   * @param url 原有访问地址 @param fileName 原有存储路径 @param original 原始文件名
   * @return 保持顶层字段及null原始名称的成功响应
   */
  public static LocalUploadResponse single(String url, String fileName, String original) {
    var result = new LocalUploadResponse();
    result.setCode(HttpStatus.SUCCESS);
    result.setMsg("操作成功");
    result.setUrl(url);
    result.setFileName(fileName);
    result.setNewFileName(FileUtils.getName(fileName));
    result.setOriginalFilename(original);
    return result;
  }

  /**
   * @param urls 地址列表 @param names 存储路径 @param newNames 存储名称 @param originals 原始名称
   * @return 维持历史逗号拼接形式的成功响应
   */
  public static LocalUploadsResponse multiple(
      List<String> urls, List<String> names, List<String> newNames, List<String> originals) {
    var result = new LocalUploadsResponse();
    result.setCode(HttpStatus.SUCCESS);
    result.setMsg("操作成功");
    result.setUrls(StringUtils.join(urls, ","));
    result.setFileNames(StringUtils.join(names, ","));
    result.setNewFileNames(StringUtils.join(newNames, ","));
    result.setOriginalFilenames(StringUtils.join(originals, ","));
    return result;
  }
}
