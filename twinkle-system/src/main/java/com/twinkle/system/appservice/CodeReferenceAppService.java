package com.twinkle.system.appservice;

import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.service.ISysCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 跨模块发号入口；复用原服务，发号允许断号且不可回收。 */
@Service
@RequiredArgsConstructor
public class CodeReferenceAppService {
  private final ISysCodeService codes;

  /**
   * 按已配置规则生成业务编号。
   *
   * @param ruleKey 服务端业务规则键，不直接暴露给HTTP
   * @return 唯一编号；最终唯一性仍由业务表约束保证
   */
  public String generate(String ruleKey) {
    if (ruleKey == null || ruleKey.isBlank()) throw new ServiceException("业务编号规则未指定，请检查业务配置。");
    return codes.generateCode(ruleKey);
  }
}
