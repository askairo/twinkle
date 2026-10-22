package com.twinkle.system.service;

import com.twinkle.system.domain.dto.dingtalk.MessageBaseRequest;
import com.twinkle.system.domain.dto.dingtalk.RobotMessage;

public interface IDingTalkMessageService {
  public void sendRobotMessage(RobotMessage message);

  public void sendRobotMarkdown(RobotMessage message);

  public void sendMessage(MessageBaseRequest request);
}

