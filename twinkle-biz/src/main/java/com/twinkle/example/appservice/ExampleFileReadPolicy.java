package com.twinkle.example.appservice;

import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.appservice.BusinessFileReadPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 附件标识不是权限；关联存在且当前用户可读业务才授予下载。 */
@Component
@RequiredArgsConstructor
public class ExampleFileReadPolicy implements BusinessFileReadPolicy {
  private final ExampleAttachmentAppService attachments;
  private final ExampleQueryAppService queries;

  /**
   * @param fileId 文件标识 @return 供应商关系是否授予当前用户读取
   */
  @Override
  public boolean canRead(String fileId) {
    if (!SecurityUtils.hasPermi("example:download")) return false;
    for (var relation : attachments.references(fileId)) {
      try {
        queries.requireReadable(relation.getBizId());
        return true;
      } catch (ServiceException denied) {
        /* Another linked business must be independently authorized. */
      }
    }
    return false;
  }
}
