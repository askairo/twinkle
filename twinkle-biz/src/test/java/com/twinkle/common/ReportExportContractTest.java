package com.twinkle.common;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.Page;
import com.twinkle.common.appservice.*;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.domain.*;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.domain.assembler.ReportTaskAssembler;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.service.IReportTaskService;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import com.twinkle.system.appservice.FileStorageAppService;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** No Spring, database, object store or real executor is started. */
class ReportExportContractTest {
  private final IReportTaskService tasks = mock(IReportTaskService.class);
  private final EasyExcelAppService excel = mock(EasyExcelAppService.class);
  private final FileStorageAppService files = mock(FileStorageAppService.class);
  private final List<String> states = new ArrayList<>();

  /**
   * @param id synthetic actor @param permissions existing permissions
   */
  private void login(long id, String... permissions) {
    var entity = new SysUser();
    entity.setUserId(id);
    entity.setUserName("fixture-" + id);
    entity.setNickName("Fixture");
    var actor = new LoginUser();
    actor.setUserId(id);
    actor.setUser(entity);
    actor.setPermissions(Set.of(permissions));
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  /** Set synthetic identity and lifecycle recorder. */
  @BeforeEach
  void setup() {
    login(9, "bizExample:list", "bizExample:query");
    when(tasks.save(any()))
        .thenAnswer(
            call -> {
              ReportTask task = call.getArgument(0);
              task.setId(42L);
              states.add(task.getStatus());
              return true;
            });
    when(tasks.transition(any(), anyList()))
        .thenAnswer(
            call -> {
              states.add(((ReportTask) call.getArgument(0)).getStatus());
              return true;
            });
  }

  /** Release test identity and transaction callback registry. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
    if (TransactionSynchronizationManager.isSynchronizationActive())
      TransactionSynchronizationManager.clearSynchronization();
  }

  /**
   * @return terminal-success supplier fixture task
   */
  private ReportTask task() {
    var task = new ReportTask();
    task.setId(42L);
    task.setCreateId(9L);
    task.setIsDel(0);
    task.setBizModel("biz_example");
    task.setStatus("SUCCESS");
    task.setFileId("fixture.xlsx");
    task.setFileName("fixture.xlsx");
    return task;
  }

  /** A successful upload closes WAITING/RUNNING into SUCCESS with an explicit file ID. */
  @Test
  void successfulLifecycle() {
    when(excel.exportAndUploadToOss(anyString(), anyList(), eq(String.class)))
        .thenReturn("fixture.xlsx");
    try (var execution = mockStatic(ContextAwareAsyncExecutor.class)) {
      execution
          .when(() -> ContextAwareAsyncExecutor.execute(any(Runnable.class)))
          .thenAnswer(
              call -> {
                ((Runnable) call.getArgument(0)).run();
                return null;
              });
      assertEquals(
          42L,
          new ReportTaskAppService(tasks, excel)
              .export(
                  "Fixture",
                  "biz_example",
                  List.of("row"),
                  (com.twinkle.common.core.ListProcessService<String, String>) values -> values,
                  String.class));
    }
    assertEquals(List.of("WAITING", "RUNNING", "SUCCESS"), states);
  }

  /** Upload failure cannot remain permanently RUNNING or masquerade as success. */
  @Test
  void missingFileEndsFailed() {
    try (var execution = mockStatic(ContextAwareAsyncExecutor.class)) {
      execution
          .when(() -> ContextAwareAsyncExecutor.execute(any(Runnable.class)))
          .thenAnswer(
              call -> {
                ((Runnable) call.getArgument(0)).run();
                return null;
              });
      new ReportTaskAppService(tasks, excel)
          .export(
              "Fixture",
              "biz_example",
              List.of("row"),
              (com.twinkle.common.core.ListProcessService<String, String>) values -> values,
              String.class);
    }
    assertEquals(List.of("WAITING", "RUNNING", "FAIL"), states);
  }

  /** Rejected executor submissions still leave a discoverable failed task. */
  @Test
  void rejectedSubmissionEndsFailed() {
    try (var execution = mockStatic(ContextAwareAsyncExecutor.class)) {
      execution
          .when(() -> ContextAwareAsyncExecutor.execute(any(Runnable.class)))
          .thenThrow(new java.util.concurrent.RejectedExecutionException("synthetic"));
      new ReportTaskAppService(tasks, excel)
          .export(
              "Fixture",
              "biz_example",
              List.of("row"),
              (com.twinkle.common.core.ListProcessService<String, String>) values -> values,
              String.class);
    }
    assertEquals(List.of("WAITING", "FAIL"), states);
  }

  /** Creating within a transaction never starts a worker before commit. */
  @Test
  void waitsForCommit() {
    TransactionSynchronizationManager.initSynchronization();
    try (var execution = mockStatic(ContextAwareAsyncExecutor.class)) {
      new ReportTaskAppService(tasks, excel)
          .export(
              "Fixture",
              "biz_example",
              List.of("row"),
              (com.twinkle.common.core.ListProcessService<String, String>) values -> values,
              String.class);
      execution.verifyNoInteractions();
      assertEquals(1, TransactionSynchronizationManager.getSynchronizations().size());
      TransactionSynchronizationManager.getSynchronizations().getFirst().afterCommit();
      execution.verify(() -> ContextAwareAsyncExecutor.execute(any(Runnable.class)));
    }
  }

  /** Per-user pending quota is checked before creating or scheduling another task. */
  @Test
  void activeQuotaIsEnforced() {
    when(tasks.activeCount(9L)).thenReturn(3L);
    assertThrows(
        ServiceException.class,
        () ->
            new ReportTaskAppService(tasks, excel)
                .export(
                    "Fixture",
                    "biz_example",
                    List.of("row"),
                    (com.twinkle.common.core.ListProcessService<String, String>) values -> values,
                    String.class));
    verify(tasks, never()).save(any());
  }

  /** Root is not exempt from ownership on task detail, link or raw file checks. */
  @Test
  void rootCannotReadAnotherPersonsExport() {
    login(1, "*:*:*");
    when(tasks.getById(42L)).thenReturn(task());
    when(tasks.references("fixture.xlsx")).thenReturn(List.of(task()));
    var center = new ExportCenterAppService(tasks, files);
    assertThrows(ServiceException.class, () -> center.detail(42L));
    assertThrows(ServiceException.class, () -> center.download(42L));
    assertThrows(ServiceException.class, () -> center.requireFileAccess("fixture.xlsx"));
    verifyNoInteractions(files);
  }

  /** A successful task is still not downloadable after business permission is absent. */
  @Test
  void currentPermissionIsRequired() {
    login(9);
    when(tasks.getById(42L)).thenReturn(task());
    assertThrows(
        ServiceException.class, () -> new ExportCenterAppService(tasks, files).download(42L));
    verifyNoInteractions(files);
  }

  /** Pending/failed tasks never yield private URLs. */
  @Test
  void onlySuccessCanGenerateLink() {
    var task = task();
    task.setStatus("RUNNING");
    when(tasks.getById(42L)).thenReturn(task);
    assertThrows(
        ServiceException.class, () -> new ExportCenterAppService(tasks, files).download(42L));
    verifyNoInteractions(files);
  }

  /** Legitimate links are signed on demand with60-second lifetime, never stored as task data. */
  @Test
  void ownerGetsShortLivedLink() {
    when(tasks.getById(42L)).thenReturn(task());
    when(files.url("fixture.xlsx")).thenReturn("http://localhost/generated.xlsx");
    var result = new ExportCenterAppService(tasks, files).download(42L);
    assertEquals(60, result.expiresInSeconds());
    assertEquals("fixture.xlsx", result.fileName());
    verify(files).url("fixture.xlsx");
  }

  /** Even root lists are forcibly filtered to its own identity and retain database total. */
  @Test
  void listAlwaysOwnsAndPreservesPagination() {
    login(1, "*:*:*");
    var page = new Page<ReportTask>(1, 10);
    page.setTotal(87);
    page.add(task());
    when(tasks.owned(any()))
        .thenAnswer(
            call -> {
              assertEquals(1L, ((ReportTaskFilter) call.getArgument(0)).getOwnerId());
              return page;
            });
    var result = new ExportCenterAppService(tasks, files).list(new ReportTaskQueryDTO());
    assertInstanceOf(Page.class, result);
    assertEquals(87, ((Page<?>) result).getTotal());
    assertEquals("42", result.getFirst().getId());
  }

  /** Startup closes residual WAITING/RUNNING into FAIL with a non-sensitive interrupt remark. */
  @Test
  void startupClosesStuckWaitingAndRunning() {
    var waiting = new ReportTask();
    waiting.setId(1L);
    waiting.setCreateId(9L);
    waiting.setIsDel(0);
    waiting.setStatus("WAITING");
    var running = new ReportTask();
    running.setId(2L);
    running.setCreateId(9L);
    running.setIsDel(0);
    running.setStatus("RUNNING");
    when(tasks.listStuck()).thenReturn(List.of(waiting, running));
    doAnswer(
            call -> {
              ReportTask t = call.getArgument(0);
              assertEquals("FAIL", t.getStatus());
              assertNull(t.getFileId());
              assertEquals(ReportTaskAssembler.INTERRUPTED_CLOSE_MESSAGE, t.getRemark());
              String remark = t.getRemark().toLowerCase();
              assertFalse(remark.contains("sql"));
              assertFalse(remark.contains("password"));
              assertFalse(remark.contains("exception"));
              assertFalse(remark.contains("stack"));
              @SuppressWarnings("unchecked")
              List<String> expected = (List<String>) call.getArgument(1);
              assertEquals(List.of("WAITING", "RUNNING"), expected);
              return true;
            })
        .when(tasks)
        .transition(any(), anyList());
    assertEquals(2, new ReportTaskAppService(tasks, excel).failInterruptedOnStartup());
    verify(tasks, times(2)).transition(any(), eq(List.of("WAITING", "RUNNING")));
  }

  /** CAS loss (task already finished) is skipped and does not throw or count as closed. */
  @Test
  void startupSkipsWhenTransitionLosesRace() {
    var stuck = new ReportTask();
    stuck.setId(3L);
    stuck.setCreateId(9L);
    stuck.setIsDel(0);
    stuck.setStatus("RUNNING");
    when(tasks.listStuck()).thenReturn(List.of(stuck));
    doReturn(false).when(tasks).transition(any(), anyList());
    assertEquals(0, new ReportTaskAppService(tasks, excel).failInterruptedOnStartup());
  }

  /** Terminal SUCCESS/FAIL are outside listStuck; empty scan leaves them untouched. */
  @Test
  void startupLeavesTerminalsUntouchedWhenNothingStuck() {
    when(tasks.listStuck()).thenReturn(List.of());
    assertEquals(0, new ReportTaskAppService(tasks, excel).failInterruptedOnStartup());
    verify(tasks, never()).transition(any(), anyList());
  }

  /** Export-center failure copy distinguishes interrupt close from ordinary export failure. */
  @Test
  void interruptedFailureMessageDiffersFromOrdinary() {
    var interrupted = task();
    interrupted.setStatus("FAIL");
    interrupted.setFileId(null);
    interrupted.setRemark(ReportTaskAssembler.INTERRUPTED_CLOSE_MESSAGE);
    var ordinary = task();
    ordinary.setStatus("FAIL");
    ordinary.setFileId(null);
    ordinary.setRemark("导出失败，请缩小筛选后重试。");
    assertEquals(
        ReportTaskAssembler.INTERRUPTED_CLOSE_MESSAGE,
        ReportTaskAssembler.view(interrupted).getFailureMessage());
    assertEquals(
        "导出失败，请缩小筛选后重新导出；持续失败请联系管理员。", ReportTaskAssembler.view(ordinary).getFailureMessage());
    assertFalse(
        ReportTaskAssembler.view(interrupted).getFailureMessage().toLowerCase().contains("sql"));
  }
}
