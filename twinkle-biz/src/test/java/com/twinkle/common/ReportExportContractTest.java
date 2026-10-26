package com.twinkle.common;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.Page;
import com.twinkle.common.appservice.*;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.domain.*;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.service.IReportTaskService;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import com.twinkle.system.appservice.FileStorageAppService;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** No Spring, database, object store or real executor is started. */
class ReportExportContractTest {
  private final IReportTaskService tasks=mock(IReportTaskService.class);
  private final EasyExcelAppService excel=mock(EasyExcelAppService.class);
  private final FileStorageAppService files=mock(FileStorageAppService.class);
  private final List<String> states=new ArrayList<>();
  /** @param id synthetic actor @param permissions existing permissions */
  private void login(long id,String...permissions){var entity=new SysUser();entity.setUserId(id);entity.setUserName("fixture-"+id);entity.setNickName("Fixture");var actor=new LoginUser();actor.setUserId(id);actor.setUser(entity);actor.setPermissions(Set.of(permissions));SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(actor,null,List.of()));}
  /** Set synthetic identity and lifecycle recorder. */
  @BeforeEach void setup(){login(9,"supplier:list","supplier:query");when(tasks.save(any())).thenAnswer(call->{ReportTask task=call.getArgument(0);task.setId(42L);states.add(task.getStatus());return true;});when(tasks.transition(any(),anyList())).thenAnswer(call->{states.add(((ReportTask)call.getArgument(0)).getStatus());return true;});}
  /** Release test identity and transaction callback registry. */
  @AfterEach void clear(){SecurityContextHolder.clearContext();if(TransactionSynchronizationManager.isSynchronizationActive())TransactionSynchronizationManager.clearSynchronization();}
  /** @return terminal-success supplier fixture task */
  private ReportTask task(){var task=new ReportTask();task.setId(42L);task.setCreateId(9L);task.setIsDel(0);task.setBizModel("biz_supplier");task.setStatus("SUCCESS");task.setFileId("fixture.xlsx");task.setFileName("fixture.xlsx");return task;}

  /** A successful upload closes WAITING/RUNNING into SUCCESS with an explicit file ID. */
  @Test void successfulLifecycle(){when(excel.exportAndUploadToOss(anyString(),anyList(),eq(String.class))).thenReturn("fixture.xlsx");try(var execution=mockStatic(ContextAwareAsyncExecutor.class)){execution.when(()->ContextAwareAsyncExecutor.execute(any(Runnable.class))).thenAnswer(call->{((Runnable)call.getArgument(0)).run();return null;});assertEquals(42L,new ReportTaskAppService(tasks,excel).export("Fixture","biz_supplier",List.of("row"),(com.twinkle.common.core.ListProcessService<String,String>)values->values,String.class));}assertEquals(List.of("WAITING","RUNNING","SUCCESS"),states);}
  /** Upload failure cannot remain permanently RUNNING or masquerade as success. */
  @Test void missingFileEndsFailed(){try(var execution=mockStatic(ContextAwareAsyncExecutor.class)){execution.when(()->ContextAwareAsyncExecutor.execute(any(Runnable.class))).thenAnswer(call->{((Runnable)call.getArgument(0)).run();return null;});new ReportTaskAppService(tasks,excel).export("Fixture","biz_supplier",List.of("row"),(com.twinkle.common.core.ListProcessService<String,String>)values->values,String.class);}assertEquals(List.of("WAITING","RUNNING","FAIL"),states);}
  /** Rejected executor submissions still leave a discoverable failed task. */
  @Test void rejectedSubmissionEndsFailed(){try(var execution=mockStatic(ContextAwareAsyncExecutor.class)){execution.when(()->ContextAwareAsyncExecutor.execute(any(Runnable.class))).thenThrow(new java.util.concurrent.RejectedExecutionException("synthetic"));new ReportTaskAppService(tasks,excel).export("Fixture","biz_supplier",List.of("row"),(com.twinkle.common.core.ListProcessService<String,String>)values->values,String.class);}assertEquals(List.of("WAITING","FAIL"),states);}
  /** Creating within a transaction never starts a worker before commit. */
  @Test void waitsForCommit(){TransactionSynchronizationManager.initSynchronization();try(var execution=mockStatic(ContextAwareAsyncExecutor.class)){new ReportTaskAppService(tasks,excel).export("Fixture","biz_supplier",List.of("row"),(com.twinkle.common.core.ListProcessService<String,String>)values->values,String.class);execution.verifyNoInteractions();assertEquals(1,TransactionSynchronizationManager.getSynchronizations().size());TransactionSynchronizationManager.getSynchronizations().getFirst().afterCommit();execution.verify(()->ContextAwareAsyncExecutor.execute(any(Runnable.class)));}}
  /** Per-user pending quota is checked before creating or scheduling another task. */
  @Test void activeQuotaIsEnforced(){when(tasks.activeCount(9L)).thenReturn(3L);assertThrows(ServiceException.class,()->new ReportTaskAppService(tasks,excel).export("Fixture","biz_supplier",List.of("row"),(com.twinkle.common.core.ListProcessService<String,String>)values->values,String.class));verify(tasks,never()).save(any());}
  /** Root is not exempt from ownership on task detail, link or raw file checks. */
  @Test void rootCannotReadAnotherPersonsExport(){login(1,"*:*:*");when(tasks.getById(42L)).thenReturn(task());when(tasks.references("fixture.xlsx")).thenReturn(List.of(task()));var center=new ExportCenterAppService(tasks,files);assertThrows(ServiceException.class,()->center.detail(42L));assertThrows(ServiceException.class,()->center.download(42L));assertThrows(ServiceException.class,()->center.requireFileAccess("fixture.xlsx"));verifyNoInteractions(files);}
  /** A successful task is still not downloadable after business permission is absent. */
  @Test void currentPermissionIsRequired(){login(9);when(tasks.getById(42L)).thenReturn(task());assertThrows(ServiceException.class,()->new ExportCenterAppService(tasks,files).download(42L));verifyNoInteractions(files);}
  /** Pending/failed tasks never yield private URLs. */
  @Test void onlySuccessCanGenerateLink(){var task=task();task.setStatus("RUNNING");when(tasks.getById(42L)).thenReturn(task);assertThrows(ServiceException.class,()->new ExportCenterAppService(tasks,files).download(42L));verifyNoInteractions(files);}
  /** Legitimate links are signed on demand with60-second lifetime, never stored as task data. */
  @Test void ownerGetsShortLivedLink(){when(tasks.getById(42L)).thenReturn(task());when(files.url("fixture.xlsx")).thenReturn("http://localhost/generated.xlsx");var result=new ExportCenterAppService(tasks,files).download(42L);assertEquals(60,result.expiresInSeconds());assertEquals("fixture.xlsx",result.fileName());verify(files).url("fixture.xlsx");}
  /** Even root lists are forcibly filtered to its own identity and retain database total. */
  @Test void listAlwaysOwnsAndPreservesPagination(){login(1,"*:*:*");var page=new Page<ReportTask>(1,10);page.setTotal(87);page.add(task());when(tasks.owned(any())).thenAnswer(call->{assertEquals(1L,((ReportTaskFilter)call.getArgument(0)).getOwnerId());return page;});var result=new ExportCenterAppService(tasks,files).list(new ReportTaskQueryDTO());assertInstanceOf(Page.class,result);assertEquals(87,((Page<?>)result).getTotal());assertEquals("42",result.getFirst().getId());}
}
