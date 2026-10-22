package com.twinkle.common.domain.assembler;

import cn.hutool.core.util.StrUtil;
import com.twinkle.common.domain.VO.ExecuteVO;
import java.util.List;

/**
 * 描述: 处理结果 Assembler
 *
 * <p>创建日期: 2026-01-27
 *
 * @author dingsheng
 */
public class ExecuteVoAssembler {

  public static String buildMessage(List<ExecuteVO> executeVOS, boolean needFailMsg) {
    List<ExecuteVO> failExecuteVOS = executeVOS.stream().filter(ExecuteVO::isFail).toList();
    long failCount = failExecuteVOS.size();
    long allCount = executeVOS.size();
    long successCount = allCount - failCount;

    StringBuilder errorMessage = new StringBuilder();
    String title = String.format("成功处理[%s]条、失败[%s]条数据\n ", successCount, failCount);
    errorMessage.append(title);
    if (needFailMsg) {
      failExecuteVOS.forEach(executeVO -> errorMessage.append(buildFailMessage(executeVO)));
    }
    return errorMessage.toString();
  }

  private static String buildFailMessage(ExecuteVO executeVO) {
    if (StrUtil.isBlank(executeVO.getBizKey())) {
      return String.format("%s\n  ", executeVO.getMessage());
    }
    return String.format(
        "%s[%s]: %s\n ", executeVO.getBizKeyName(), executeVO.getBizKey(), executeVO.getMessage());
  }
}

