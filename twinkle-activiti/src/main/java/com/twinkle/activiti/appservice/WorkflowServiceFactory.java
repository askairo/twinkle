package com.twinkle.activiti.appservice;

import com.twinkle.common.annotation.BizModel;
import java.util.HashMap;
import java.util.Map;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * 描述: 获取实现了WorkflowService服务
 *
 * <p>通过@BizModel
 *
 * <p>创建日期: 2025-08-11
 *
 * @author dingsheng
 */
@Component
public class WorkflowServiceFactory {

  private final Map<String, WorkflowService> serviceMap = new HashMap<>();

  private final WorkflowService defaultWorkflowService;

  public WorkflowServiceFactory(
      Map<String, WorkflowService> services,
      @Qualifier("defaultWorkflowService") WorkflowService defaultWorkflowService) {

    this.defaultWorkflowService = defaultWorkflowService;

    for (WorkflowService service : services.values()) {
      Class<?> targetClass = AopUtils.getTargetClass(service);
      BizModel annotation = targetClass.getAnnotation(BizModel.class);
      if (annotation != null) {
        serviceMap.put(annotation.value(), service);
      }
    }
  }

  public WorkflowService getService(String bizModel) {
    return serviceMap.getOrDefault(bizModel, defaultWorkflowService);
  }
}

