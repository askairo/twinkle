package com.twinkle.common.utils.email.read;

import lombok.Data;

@Data
public class FailedMail {
  private final String messageId;
  private final String reason;
}

