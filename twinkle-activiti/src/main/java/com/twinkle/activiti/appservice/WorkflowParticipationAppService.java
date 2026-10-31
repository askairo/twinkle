package com.twinkle.activiti.appservice;

import com.twinkle.activiti.service.IWorkflowService;
import com.twinkle.common.utils.SecurityUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 业务模块查询当前账号参与范围的公开边界，不跨模块读取引擎表。 */
@Service
@RequiredArgsConstructor
public class WorkflowParticipationAppService {
  private final IWorkflowService workflows;

  /**
   * @param model 服务端指定的业务模型 @return 当前或历史任务参与的业务ID
   */
  @Transactional(readOnly = true)
  public List<Long> currentBusinessIds(String model) {
    return workflows.participantBusinessIds(model, SecurityUtils.getLoginUser().getUsername());
  }
}
