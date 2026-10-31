package com.twinkle.example.appservice;

import com.twinkle.common.exception.ServiceException;
import com.twinkle.example.domain.dto.ExampleDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 创建幂等边界必须在命令事务之外，不能在回滚标记的事务内吞掉唯一键冲突。 */
@Service
@RequiredArgsConstructor
public class ExampleCreationAppService {
  private final ExampleAppService examples;
  private final ExampleCommandAppService commands;

  /**
   * @param dto 创建资料与可选重试键 @param submit 是否原子提交 @return 唯一提交结果
   */
  public String create(ExampleDTO dto, boolean submit) {
    String prior = examples.createdRequest(dto, submit);
    if (prior != null) return prior;
    try {
      return commands.create(dto, submit);
    } catch (ServiceException failure) {
      String winner = examples.createdRequest(dto, submit);
      if (winner != null) return winner;
      throw failure;
    }
  }
}
