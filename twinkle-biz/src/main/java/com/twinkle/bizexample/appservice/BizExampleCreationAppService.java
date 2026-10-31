package com.twinkle.bizexample.appservice;

import com.twinkle.bizexample.domain.dto.BizExampleDTO;
import com.twinkle.common.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 创建幂等边界必须在命令事务之外，不能在回滚标记的事务内吞掉唯一键冲突。 */
@Service
@RequiredArgsConstructor
public class BizExampleCreationAppService {
  private final BizExampleAppService bizExamples;
  private final BizExampleCommandAppService commands;

  /**
   * @param dto 创建资料与可选重试键 @param submit 是否原子提交 @return 唯一提交结果
   */
  public String create(BizExampleDTO dto, boolean submit) {
    String prior = bizExamples.createdRequest(dto, submit);
    if (prior != null) return prior;
    try {
      return commands.create(dto, submit);
    } catch (ServiceException failure) {
      String winner = bizExamples.createdRequest(dto, submit);
      if (winner != null) return winner;
      throw failure;
    }
  }
}
