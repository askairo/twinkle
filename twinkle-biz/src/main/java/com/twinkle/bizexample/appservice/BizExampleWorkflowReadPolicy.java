package com.twinkle.bizexample.appservice;

import com.twinkle.activiti.appservice.WorkflowReadPolicy;
import com.twinkle.common.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 供应商流程、资料采用同一服务端可读范围，不放宽其他业务。 */
@Component
@RequiredArgsConstructor
public class BizExampleWorkflowReadPolicy implements WorkflowReadPolicy {
  private final BizExampleAppService bizExamples;

  /**
   * @return 本策略业务模型
   */
  @Override
  public String model() {
    return BizExampleAppService.BIZ_MODEL;
  }

  /**
   * @param businessId 主键 @return 当前用户是否拥有业务读取权限
   */
  @Override
  public boolean canRead(Long businessId) {
    try {
      bizExamples.requireReadable(businessId);
      return true;
    } catch (ServiceException denied) {
      return false;
    }
  }
}
