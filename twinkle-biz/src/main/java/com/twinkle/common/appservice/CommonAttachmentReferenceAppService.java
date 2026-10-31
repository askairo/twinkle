package com.twinkle.common.appservice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.service.ICommonAttachmentService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 可信业务编排使用的关联边界，不直接暴露给HTTP；调用方先校验业务权限与父行锁。 */
@Service
@RequiredArgsConstructor
public class CommonAttachmentReferenceAppService {
  private final ICommonAttachmentService attachments;

  /**
   * @param model 服务器模型 @param id 已授权业务ID @param type 附件业务类型 @return 关联实体
   */
  @Transactional(readOnly = true)
  public List<CommonAttachment> list(String model, Long id, String type) {
    return attachments.list(
        new LambdaQueryWrapper<CommonAttachment>()
            .eq(CommonAttachment::getBizModel, model)
            .eq(CommonAttachment::getBizId, id)
            .eq(CommonAttachment::getBizType, type)
            .orderByAsc(CommonAttachment::getId));
  }

  /**
   * @param model 模型 @param fileId 文件标识 @param type 业务类型 @return 对应关系，供业务逐个授权
   */
  @Transactional(readOnly = true)
  public List<CommonAttachment> references(String model, String fileId, String type) {
    return attachments.list(
        new LambdaQueryWrapper<CommonAttachment>()
            .eq(CommonAttachment::getBizModel, model)
            .eq(CommonAttachment::getFileId, fileId)
            .eq(CommonAttachment::getBizType, type));
  }

  /**
   * 替换关联，不删除存储对象；旧关系保留稳定ID。
   *
   * @param model 服务器模型 @param id 已持锁业务ID @param type 业务类型 @param selected 已校验文件关系
   */
  @Transactional(rollbackFor = Exception.class)
  public void replace(String model, Long id, String type, List<CommonAttachment> selected) {
    List<CommonAttachment> old = list(model, id, type);
    Set<String> kept = new HashSet<>();
    for (CommonAttachment row : selected) {
      kept.add(row.getFileId());
      if (old.stream().noneMatch(existing -> existing.getFileId().equals(row.getFileId())))
        attachments.save(row);
    }
    for (CommonAttachment row : old)
      if (!kept.contains(row.getFileId())) attachments.removeById(row.getId());
  }
}
