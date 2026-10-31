package com.twinkle.example;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.exception.ServiceException;
import com.twinkle.example.appservice.ExampleAppService;
import com.twinkle.example.domain.dto.ExampleDTO;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

/** 幂等恢复在创建事务退出后执行，不吞掉未提交事务错误。 */
class ExampleCreationTest {
  private static PlatformTransactionManager passthroughTx() {
    return new PlatformTransactionManager() {
      @Override
      public TransactionStatus getTransaction(TransactionDefinition definition) {
        return new SimpleTransactionStatus();
      }

      @Override
      public void commit(TransactionStatus status) {}

      @Override
      public void rollback(TransactionStatus status) {}
    };
  }

  private ExampleAppService service() {
    return mock(
        ExampleAppService.class,
        withSettings()
            .useConstructor(
                mock(com.twinkle.example.service.ExampleService.class),
                mock(com.twinkle.system.appservice.CodeReferenceAppService.class),
                mock(com.twinkle.activiti.appservice.WorkflowAccessAppService.class),
                mock(com.twinkle.activiti.appservice.IProcessAppService.class),
                mock(com.twinkle.activiti.appservice.WorkflowRoleAppService.class),
                mock(com.twinkle.common.appservice.CommonAttachmentReferenceAppService.class),
                mock(com.twinkle.system.appservice.FileStorageAppService.class),
                mock(com.twinkle.todoremind.appservice.TodoRemindAppService.class),
                passthroughTx())
            .defaultAnswer(CALLS_REAL_METHODS));
  }

  /** 已提交的同一意图不再调用写命令。 */
  @Test
  void committedRetryDoesNotWriteAgain() {
    var app = service();
    var dto = new ExampleDTO();
    doReturn("7").when(app).createdRequest(dto, true);
    assertEquals("7", app.createWithIdempotency(dto, true));
    verify(app, never()).createAndMaybeSubmit(any(), anyBoolean());
  }

  /** 首次写入失败回滚后，可读取并发赢家，不重复启动流程。 */
  @Test
  void uniqueConflictCanResolveCommittedWinner() {
    var app = service();
    var dto = new ExampleDTO();
    doReturn(null, "7").when(app).createdRequest(dto, true);
    doThrow(new ServiceException("conflict", 409)).when(app).createAndMaybeSubmit(dto, true);
    assertEquals("7", app.createWithIdempotency(dto, true));
    verify(app, times(1)).createAndMaybeSubmit(dto, true);
  }

  /** 没有同键赢家的真实业务失败必须原样返回。 */
  @Test
  void unrelatedFailureIsNotSuccess() {
    var app = service();
    var dto = new ExampleDTO();
    var error = new ServiceException("invalid role");
    doReturn(null).when(app).createdRequest(dto, true);
    doThrow(error).when(app).createAndMaybeSubmit(dto, true);
    assertSame(
        error, assertThrows(ServiceException.class, () -> app.createWithIdempotency(dto, true)));
  }
}
