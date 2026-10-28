package com.twinkle.memo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.memo.appservice.MemoAppService;
import com.twinkle.memo.domain.Memo;
import com.twinkle.memo.domain.dto.MemoDTO;
import com.twinkle.memo.service.MemoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/** AppService 权限/归属/0 行更新；不启动 Spring。 */
class MemoAppServiceTest {
  private final MemoService service = mock(MemoService.class);
  private final MemoAppService app = new MemoAppService(service);

  @AfterEach
  void resetMocks() {
    Mockito.reset(service);
  }

  @Test
  void createRejectsMissingAddPermission() {
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(() -> SecurityUtils.hasPermi("memo:add")).thenReturn(false);
      MemoDTO dto = new MemoDTO();
      dto.setTitle("x");
      ServiceException ex = assertThrows(ServiceException.class, () -> app.create(dto));
      assertTrue(ex.getMessage().contains("memo:add"));
      verifyNoInteractions(service);
    }
  }

  @Test
  void updateRejectsZeroRows() {
    Memo existing = new Memo();
    existing.setId(3L);
    existing.setOwnerId(8L);
    existing.setTitle("old");
    when(service.find(3L)).thenReturn(existing);
    when(service.updateExisting(any())).thenReturn(0);
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(() -> SecurityUtils.hasPermi("memo:edit")).thenReturn(true);
      security.when(SecurityUtils::getUserId).thenReturn(8L);
      security.when(() -> SecurityUtils.isAdmin(8L)).thenReturn(false);
      security.when(SecurityUtils::getUsername).thenReturn("u");
      security.when(SecurityUtils::getNickName).thenReturn("U");
      MemoDTO dto = new MemoDTO();
      dto.setTitle("new");
      ServiceException ex = assertThrows(ServiceException.class, () -> app.update(3L, dto));
      assertTrue(ex.getMessage().contains("未更新"));
    }
  }

  @Test
  void detailRejectsOtherOwner() {
    Memo existing = new Memo();
    existing.setId(1L);
    existing.setOwnerId(2L);
    existing.setTitle("secret");
    when(service.find(1L)).thenReturn(existing);
    try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
      security.when(() -> SecurityUtils.hasPermi("memo:query")).thenReturn(true);
      security.when(SecurityUtils::getUserId).thenReturn(9L);
      security.when(() -> SecurityUtils.isAdmin(9L)).thenReturn(false);
      ServiceException ex = assertThrows(ServiceException.class, () -> app.detail(1L));
      assertEquals(403, ex.getCode());
    }
  }
}
