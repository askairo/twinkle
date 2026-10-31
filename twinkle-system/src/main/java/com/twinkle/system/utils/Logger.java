package com.twinkle.system.utils;

import com.twinkle.common.utils.spring.SpringUtils;
import com.twinkle.system.domain.CommonLog;
import com.twinkle.system.service.ICommonLogService;

public class Logger {
  private static final ICommonLogService logService = SpringUtils.getBean(ICommonLogService.class);

  public static void info(String keys, String bizModel, String content) {

    logService.asyncSave(Logger.buildLog(keys, bizModel, "info", content, null));
  }

  public static void error(String keys, String bizModel, String content, String exception) {
    logService.asyncSave(Logger.buildLog(keys, bizModel, "error", content, exception));
  }

  public static void error(String keys, String bizModel, String content, Throwable throwable) {
    logService.asyncSave(
        Logger.buildLog(keys, bizModel, "error", content, throwableToString(throwable)));
  }

  public static void warn(String keys, String bizModel, String content, String exception) {
    logService.asyncSave(Logger.buildLog(keys, bizModel, "warn", content, exception));
  }

  public static void debug(String keys, String bizModel, String content) {
    logService.asyncSave(Logger.buildLog(keys, bizModel, "debug", content, null));
  }

  public static CommonLog buildLog(
      String keys, String bizModel, String level, String content, String exception) {
    return CommonLog.builder()
        .search(keys)
        .bizModel(bizModel)
        .level(level)
        .content(content)
        .exception(exception)
        .build();
  }

  public static String throwableToString(Throwable throwable) {
    if (throwable == null) {
      return null;
    }
    java.io.StringWriter sw = new java.io.StringWriter();
    java.io.PrintWriter pw = new java.io.PrintWriter(sw);
    throwable.printStackTrace(pw);
    return sw.toString();
  }
}
