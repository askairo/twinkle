package com.twinkle.bizexample.appservice;

import com.twinkle.bizexample.domain.BizExample;
import com.twinkle.bizexample.domain.assembler.BizExampleAssembler;
import com.twinkle.bizexample.domain.vo.BizExampleAttachmentVO;
import com.twinkle.common.appservice.*;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.appservice.FileStorageAppService;
import java.io.InputStream;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 资质关联编排；调用方必须先校验供应商读权限或持父行锁校验可编辑状态。 */
@Service
@RequiredArgsConstructor
public class BizExampleAttachmentAppService implements ProtectedAttachmentModel {
  public static final String TYPE = "biz_example_qualification";
  private final CommonAttachmentReferenceAppService relations;
  private final FileStorageAppService files;

  /**
   * @return 本业务的受保护模型
   */
  @Override
  public String model() {
    return BizExample.BIZ_MODEL;
  }

  /**
   * @param id 已授权供应商 @return 资质附件元数据
   */
  @Transactional(readOnly = true)
  public List<BizExampleAttachmentVO> list(Long id) {
    return BizExampleAssembler.attachments(relations.list(model(), id, TYPE));
  }

  /**
   * @param fileId 已存在文件 @return 本模型的关联，交给调用方逐个验证业务读范围
   */
  @Transactional(readOnly = true)
  public List<CommonAttachment> references(String fileId) {
    return relations.references(model(), fileId, TYPE);
  }

  /**
   * @param id 已持锁且可编辑的供应商 @param fileIds 完整选择，null保留旧关系，空集合解绑
   */
  @Transactional(rollbackFor = Exception.class)
  public void replace(Long id, List<String> fileIds) {
    if (fileIds == null) return;
    if (fileIds.size() > 10 || new HashSet<>(fileIds).size() != fileIds.size())
      throw new ServiceException("资质附件最多10份且不能重复，请核对选择。");
    var old = relations.list(model(), id, TYPE);
    List<CommonAttachment> selected = new ArrayList<>();
    for (String fileId : fileIds) {
      if (fileId == null || fileId.isBlank() || fileId.length() > 255)
        throw new ServiceException("资质文件标识无效，请重新上传。");
      var existing = old.stream().filter(row -> fileId.equals(row.getFileId())).findFirst();
      if (existing.isPresent()) {
        selected.add(existing.get());
        continue;
      }
      var file = files.requireOwned(fileId);
      if (file.getContentType() == null
          || !Set.of("application/pdf", "image/jpeg", "image/png").contains(file.getContentType()))
        throw new ServiceException("资质文件仅支持PDF、JPEG和PNG，请重新上传。");
      try (InputStream stream = files.open(fileId)) {
        byte[] header = stream.readNBytes(8);
        boolean pdf =
            header.length >= 5
                && header[0] == '%'
                && header[1] == 'P'
                && header[2] == 'D'
                && header[3] == 'F'
                && header[4] == '-';
        boolean jpeg =
            header.length >= 3
                && (header[0] & 255) == 255
                && (header[1] & 255) == 216
                && (header[2] & 255) == 255;
        boolean png = Arrays.equals(header, new byte[] {(byte) 137, 80, 78, 71, 13, 10, 26, 10});
        if (!("application/pdf".equals(file.getContentType()) && pdf
            || "image/jpeg".equals(file.getContentType()) && jpeg
            || "image/png".equals(file.getContentType()) && png))
          throw new ServiceException("资质内容与文件类型不符，请上传有效PDF或图片。");
      } catch (java.io.IOException error) {
        throw new ServiceException("读取资质文件失败，请重新上传后保存。");
      }
      selected.add(BizExampleAssembler.attachment(id, file, TYPE, new Date()));
    }
    relations.replace(model(), id, TYPE, selected);
  }
}
