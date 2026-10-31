package com.twinkle.example;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.exception.ServiceException;
import com.twinkle.example.appservice.*;
import com.twinkle.example.domain.dto.ExampleDTO;
import org.junit.jupiter.api.Test;

/** 幂等恢复在创建事务退出后执行，不吞掉未提交事务错误。 */
class ExampleCreationTest {
  /** 已提交的同一意图不再调用写命令。 */
  @Test
  void committedRetryDoesNotWriteAgain() {
    var app = mock(ExampleAppService.class);
    var commands = mock(ExampleCommandAppService.class);
    var dto = new ExampleDTO();
    when(app.createdRequest(dto, true)).thenReturn("7");
    assertEquals("7", new ExampleCreationAppService(app, commands).create(dto, true));
    verifyNoInteractions(commands);
  }

  /** 首次写入失败回滚后，可读取并发赢家，不重复启动流程。 */
  @Test
  void uniqueConflictCanResolveCommittedWinner() {
    var app = mock(ExampleAppService.class);
    var commands = mock(ExampleCommandAppService.class);
    var dto = new ExampleDTO();
    when(app.createdRequest(dto, true)).thenReturn(null, "7");
    when(commands.create(dto, true)).thenThrow(new ServiceException("conflict", 409));
    assertEquals("7", new ExampleCreationAppService(app, commands).create(dto, true));
    verify(commands, times(1)).create(dto, true);
  }

  /** 没有同键赢家的真实业务失败必须原样返回。 */
  @Test
  void unrelatedFailureIsNotSuccess() {
    var app = mock(ExampleAppService.class);
    var commands = mock(ExampleCommandAppService.class);
    var dto = new ExampleDTO();
    var error = new ServiceException("invalid role");
    when(commands.create(dto, true)).thenThrow(error);
    assertSame(
        error,
        assertThrows(
            ServiceException.class,
            () -> new ExampleCreationAppService(app, commands).create(dto, true)));
  }
}
