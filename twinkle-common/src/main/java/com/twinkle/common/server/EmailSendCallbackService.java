package com.twinkle.common.server;

import com.twinkle.common.enums.YesNoState;

/** 电子邮件发送回调服务 */
public interface EmailSendCallbackService {
  /**
   * 发送状态改变
   *
   * @param id emailSendRecordId
   * @param bizId 业务id
   * @param status 状态 1-成功 0-失败
   */
  void onSendStatusChanged(Long id, Long bizId, YesNoState status);
}

