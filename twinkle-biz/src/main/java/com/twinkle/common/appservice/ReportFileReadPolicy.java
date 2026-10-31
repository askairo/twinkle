package com.twinkle.common.appservice;

import com.twinkle.system.appservice.BusinessFileReadPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 报表文件的归属校验覆盖普通文件入口，管理员/其他业务关系不能旁路。 */
@Component
@RequiredArgsConstructor
public class ReportFileReadPolicy implements BusinessFileReadPolicy {
  private final ExportCenterAppService center;

  /**
   * @param fileId 文件标识
   */
  @Override
  public void requireAccess(String fileId) {
    center.requireFileAccess(fileId);
  }

  /**
   * @param fileId 文件标识
   * @return 是否具备有效本人报表关系
   */
  @Override
  public boolean canRead(String fileId) {
    return center.requireFileAccess(fileId);
  }
}
