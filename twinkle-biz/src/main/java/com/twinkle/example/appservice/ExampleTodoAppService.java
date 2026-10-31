package com.twinkle.example.appservice;

import com.twinkle.activiti.service.IWorkflowService;
import com.twinkle.common.enums.BizDataTypeEnum;
import com.twinkle.common.enums.BizTypeEnum;
import com.twinkle.common.enums.WorkflowStatus;
import com.twinkle.example.domain.Example;
import com.twinkle.workbench.service.TodoCountFetcher;
import com.twinkle.workbench.vo.TodoVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 业务功能示例工作台待办统计；走通用 TodoCountFetcher，不单独暴露业务 HTTP。 */
@Service
@RequiredArgsConstructor
public class ExampleTodoAppService implements TodoCountFetcher {
  private final IWorkflowService workflowService;

  @Override
  public TodoVO fetchTodoCounts(Long userId) {
    return buildTodo(BizDataTypeEnum.MY_DATA.getCode(), userId);
  }

  @Override
  public TodoVO otherTodoCounts(Long userId) {
    return buildTodo(BizDataTypeEnum.OTHER_DATA.getCode(), userId);
  }

  private TodoVO buildTodo(int dataType, Long userId) {
    return TodoVO.builder()
        .sn(BizTypeEnum.EXAMPLE.getSn())
        .businessKey(BizTypeEnum.EXAMPLE.getKey())
        .businessName(BizTypeEnum.EXAMPLE.getName())
        .reiteratedCount(
            workflowService.selectCountByParam(
                List.of(WorkflowStatus.TO_BE_REITERATED.getCode()),
                userId,
                dataType,
                Example.BIZ_MODEL))
        .pendingCount(
            workflowService.selectCountByParam(
                WorkflowStatus.getApprovalStatus(), userId, dataType, Example.BIZ_MODEL))
        .dataType(dataType)
        .build();
  }
}
