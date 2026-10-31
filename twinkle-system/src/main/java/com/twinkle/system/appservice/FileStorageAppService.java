package com.twinkle.system.appservice;

import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.domain.FileUploadRecord;
import com.twinkle.system.service.IFileManager;
import com.twinkle.system.service.IFileUploadRecordService;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** 文件接口的授权和业务编排，不向 HTTP 层暴露存储 SDK。 */
@Service
@RequiredArgsConstructor
public class FileStorageAppService {
  private final IFileManager files;
  private final IFileUploadRecordService records;
  private final org.springframework.beans.factory.ObjectProvider<BusinessFileReadPolicy>
      businessPolicies;

  /**
   * 上传当前用户文件。
   *
   * @param file 非空文件
   * @return 文件标识
   */
  public String upload(MultipartFile file) {
    if (file.isEmpty()) throw new ServiceException("请选择非空文件后重新上传。");
    return files.upload(file);
  }

  /**
   * 验证文件访问范围。
   *
   * @param fileId 文件标识
   * @return 已授权的文件元数据
   */
  public FileUploadRecord requireAccess(String fileId) {
    if (fileId == null || fileId.length() > 255) throw new ServiceException("文件标识无效。");
    FileUploadRecord record = records.selectFileUploadRecordByFileId(fileId);
    if (record == null || Integer.valueOf(1).equals(record.getIsDel()))
      throw new ServiceException("文件不存在，请刷新附件列表。");
    businessPolicies.orderedStream().forEach(policy -> policy.requireAccess(fileId));
    if (!SecurityUtils.isAdmin(SecurityUtils.getUserId())
        && !SecurityUtils.getUsername().equals(record.getCreateBy())
        && businessPolicies.orderedStream().noneMatch(policy -> policy.canRead(fileId))) {
      throw new ServiceException("当前账号无权访问该文件。", 403);
    }
    return record;
  }

  /**
   * 业务绑定只认上传者，不能借用其他业务授予的读取权限。
   *
   * @param fileId 文件标识 @return 本人上传的文件元数据
   */
  public FileUploadRecord requireOwned(String fileId) {
    FileUploadRecord record = records.selectFileUploadRecordByFileId(fileId);
    if (record == null
        || Integer.valueOf(1).equals(record.getIsDel())
        || !SecurityUtils.getLoginUser().getUsername().equals(record.getCreateBy()))
      throw new ServiceException("只能绑定本人上传的文件，请重新上传资质。", 403);
    return record;
  }

  /**
   * 读取已验证的文件流。
   *
   * @param fileId 文件标识
   * @return 调用方负责关闭的输入流
   */
  public InputStream open(String fileId) {
    requireAccess(fileId);
    return files.getObject(fileId);
  }

  /**
   * 获取短期私有存储下载链接。
   *
   * @param fileId 文件标识
   * @return 有效期 60 秒的签名链接
   */
  public String url(String fileId) {
    requireAccess(fileId);
    return files.getPresignedFileUrl(fileId, 60);
  }
}
