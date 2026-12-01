package com.twinkle.common.exception;

import com.twinkle.common.exception.base.BaseException;

public class AppServiceException extends BaseException {
  private static final long serialVersionUID = 1L;

  public AppServiceException(String code, String message) {
    super(
        "appService",
        code,
        new Object[] {},
        String.format("Exception raised appService Call:%s", message));
  }

  public AppServiceException(String message) {
    super("appService", String.format("Exception raised appService Call:%s", message));
  }
}
