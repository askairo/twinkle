package com.twinkle.bizexample.appservice;

import com.twinkle.bizexample.domain.dto.BizExampleDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 保存并提交的外层事务；启动失败不能留下半份主从资料。 */
@Service
@RequiredArgsConstructor
public class BizExampleCommandAppService {
  private final BizExampleAppService bizExamples;

  /**
   * @param dto 输入资料 @param submit 是否保存并提交 @return 创建主键
   */
  @Transactional(rollbackFor = Exception.class)
  public String create(BizExampleDTO dto, boolean submit) {
    String id = bizExamples.create(dto, submit);
    if (submit) bizExamples.submit(Long.valueOf(id));
    return id;
  }

  /**
   * @param id 供应商主键 @param dto 完整资料 @param submit 是否保存并提交
   */
  @Transactional(rollbackFor = Exception.class)
  public void update(Long id, BizExampleDTO dto, boolean submit) {
    bizExamples.update(id, dto);
    if (submit) bizExamples.submit(id);
  }
}
