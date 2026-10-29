package com.twinkle.activiti.appservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.service.MultiApprovalService;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.server.CommonTagService;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/** 驳回必须先引擎 rollback，再跑 after 钩子（提醒 sync 依赖新 active task）。 */
class AbstractWorkflowRollbackOrderTest {
  @BeforeEach
  void authenticate() {
    SysUser user = new SysUser();
    user.setUserName("fixture_actor");
    user.setUserId(42L);
    user.setNickName("Fixture");
    var actor = new LoginUser(42L, 1L, user, Set.of(), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void rollbackRunsBizThenEngineThenAfterHook() throws Exception {
    List<String> order = new ArrayList<>();
    IProcessAppService processes = mock(IProcessAppService.class);
    doAnswer(
            inv -> {
              order.add("engine-rollback");
              return null;
            })
        .when(processes)
        .rollback(any());

    AbstractWorkflowService service =
        new AbstractWorkflowService() {
          @Override
          protected void doBizRollback(ApprovalInfo2DTO dto) {
            order.add("biz-rollback");
          }

          @Override
          protected void doBizAfterRollback(ApprovalInfo2DTO dto) {
            order.add("after-rollback");
          }
        };
    inject(service, "processAppService", processes);
    inject(service, "workflowAppService", mock(WorkflowAppService.class));
    inject(service, "commonTagService", mock(CommonTagService.class));
    inject(service, "workflowAccess", mock(WorkflowAccessAppService.class));
    inject(service, "multiApproval", mock(MultiApprovalService.class));

    ApprovalInfo2DTO dto = new ApprovalInfo2DTO();
    dto.setState(0);
    dto.setBizModel("biz_application");
    dto.setBizId(9L);
    service.approval(dto);

    assertEquals(List.of("biz-rollback", "engine-rollback", "after-rollback"), order);
  }

  private static void inject(Object target, String field, Object value) throws Exception {
    Field f = AbstractWorkflowService.class.getDeclaredField(field);
    f.setAccessible(true);
    f.set(target, value);
  }
}
