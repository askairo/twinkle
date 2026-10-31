package com.twinkle.example.appservice;

import com.twinkle.example.domain.dto.ExampleDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 保存并提交的外层事务；启动失败不能留下半份主从资料。 */
@Service
@RequiredArgsConstructor
public class ExampleCommandAppService {
  private final ExampleAppService examples;

  /**
   * @param dto 输入资料 @param submit 是否保存并提交 @return 创建主键
   */
  @Transactional(rollbackFor = Exception.class)
  public String create(ExampleDTO dto, boolean submit) {
    String id = examples.create(dto, submit);
    if (submit) examples.submit(Long.valueOf(id));
    return id;
  }

  /**
   * @param id 供应商主键 @param dto 完整资料 @param submit 是否保存并提交
   */
  @Transactional(rollbackFor = Exception.class)
  public void update(Long id, ExampleDTO dto, boolean submit) {
    examples.update(id, dto);
    if (submit) examples.submit(id);
  }
}
