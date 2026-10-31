package com.twinkle.example;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.appservice.WorkflowService;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.common.appservice.*;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.service.ICommonAttachmentService;
import com.twinkle.example.appservice.*;
import com.twinkle.system.appservice.*;
import com.twinkle.system.domain.FileUploadRecord;
import com.twinkle.system.service.*;
import java.io.ByteArrayInputStream;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/** 隔离验证新增业务读授权与旧HTTP防旁路，不启动Spring。 */
class ExampleBoundaryTest {
  /** 构造当前认证身份，不使用共享管理员。 */
  @BeforeEach
  void authenticate() {
    SysUser user = new SysUser();
    user.setUserName("fixture_actor");
    user.setUserId(42L);
    var actor =
        new LoginUser(42L, 1L, user, Set.of("example:query", "example:download"), List.of());
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
  }

  /** 清理线程身份。 */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  /** 未注册业务仍默认上一历史节点，供应商单独回申请人。 */
  @Test
  void rollbackDefaultIsBusinessSpecific() {
    WorkflowService normal = mock(WorkflowService.class, CALLS_REAL_METHODS);
    assertNull(normal.defaultRollbackTarget());
    assertEquals(
        ProcessConstants.TASK_APPLY_NODE,
        new ExampleWorkflowAppService(
                mock(ExampleAppService.class),
                mock(ExampleQueryAppService.class),
                mock(com.twinkle.todoremind.appservice.TodoRemindAppService.class))
            .defaultRollbackTarget());
  }

  /** 查看共享资料不能通过通用接口补写历史或作废。 */
  @Test
  void sharedReadNeverAuthorizesUnsupportedWrites() {
    var workflow =
        new ExampleWorkflowAppService(
            mock(ExampleAppService.class),
            mock(ExampleQueryAppService.class),
            mock(com.twinkle.todoremind.appservice.TodoRemindAppService.class));
    assertThrows(
        ServiceException.class,
        () -> workflow.supplement(new com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO()));
    assertThrows(
        ServiceException.class,
        () -> workflow.invalid(new com.twinkle.activiti.domain.dto.ApprovalInfo2DTO()));
  }

  /** 新业务流程读取不能放宽为任意已认证者。 */
  @Test
  void workflowReadDelegatesBusinessAuthorization() {
    ExampleQueryAppService queries = mock(ExampleQueryAppService.class);
    var policy =
        new ExampleWorkflowAppService(
            mock(ExampleAppService.class),
            queries,
            mock(com.twinkle.todoremind.appservice.TodoRemindAppService.class));
    when(queries.requireReadable(7L)).thenThrow(new ServiceException("Denied", 403));
    assertFalse(policy.canRead(7L));
    when(queries.requireReadable(8L)).thenReturn(new com.twinkle.example.domain.Example());
    assertTrue(policy.canRead(8L));
  }

  /** 下载被业务授权，不等于可以借用他人的文件进行新绑定。 */
  @Test
  void sharedReadDoesNotGrantOwnership() {
    var manager = mock(IFileManager.class);
    var records = mock(IFileUploadRecordService.class);
    ObjectProvider<BusinessFileReadPolicy> provider = mock(ObjectProvider.class);
    when(provider.orderedStream())
        .thenAnswer(inv -> Stream.of((BusinessFileReadPolicy) id -> true));
    var files = new FileStorageAppService(manager, records, provider);
    FileUploadRecord row = new FileUploadRecord();
    row.setCreateBy("another_actor");
    row.setFileId("shared.png");
    when(records.selectFileUploadRecordByFileId("shared.png")).thenReturn(row);
    assertSame(row, files.requireAccess("shared.png"));
    assertThrows(ServiceException.class, () -> files.requireOwned("shared.png"));
  }

  /** 普通个人文件仍可读，但先咨询受保护文件约束，不能绕过报表归属。 */
  @Test
  void personalOwnerAccessRemains() {
    var records = mock(IFileUploadRecordService.class);
    ObjectProvider<BusinessFileReadPolicy> provider = mock(ObjectProvider.class);
    var files = new FileStorageAppService(mock(IFileManager.class), records, provider);
    FileUploadRecord row = new FileUploadRecord();
    row.setCreateBy("fixture_actor");
    when(records.selectFileUploadRecordByFileId("own.png")).thenReturn(row);
    assertSame(row, files.requireAccess("own.png"));
    verify(provider).orderedStream();
    verifyNoMoreInteractions(provider);
  }

  /** 旧通用详情/删除接口不得绕过受保护模型，包含管理员调用路径。 */
  @Test
  void genericAttachmentCannotReadOrRemoveSupplierRelation() {
    var service = mock(ICommonAttachmentService.class);
    ObjectProvider<ProtectedAttachmentModel> policies = mock(ObjectProvider.class);
    when(policies.orderedStream())
        .thenAnswer(inv -> Stream.of((ProtectedAttachmentModel) () -> "biz_example"));
    var boundary = new CommonAttachmentHttpAppService(service, policies);
    var row = new CommonAttachment();
    row.setBizModel("biz_example");
    when(service.getById(7L)).thenReturn(row);
    assertThrows(ServiceException.class, () -> boundary.detail(7L));
    assertThrows(ServiceException.class, () -> boundary.remove(7L));
    verify(service, never()).removeById(any(java.io.Serializable.class));
  }

  /** 老元数据缺类型时给出可行动错误，而非Set.contains(null)空指针。 */
  @Test
  void missingUploadMimeFailsClosed() {
    var relations = mock(CommonAttachmentReferenceAppService.class);
    var files = mock(FileStorageAppService.class);
    when(relations.list(anyString(), anyLong(), anyString())).thenReturn(List.of());
    when(files.requireOwned("legacy.png")).thenReturn(new FileUploadRecord());
    var app =
        new ExampleAppService(
            mock(com.twinkle.example.service.ExampleService.class),
            mock(CodeReferenceAppService.class),
            mock(com.twinkle.activiti.appservice.WorkflowAccessAppService.class),
            mock(com.twinkle.activiti.appservice.IProcessAppService.class),
            mock(com.twinkle.activiti.appservice.WorkflowRoleAppService.class),
            relations,
            files,
            mock(com.twinkle.todoremind.appservice.TodoRemindAppService.class),
            mock(org.springframework.transaction.PlatformTransactionManager.class));
    assertThrows(
        ServiceException.class, () -> app.replaceQualifications(1L, List.of("legacy.png")));
    verify(relations, never()).replace(anyString(), anyLong(), anyString(), anyList());
  }

  /** MIME声明无法让非图片内容进入资质关系。 */
  @Test
  void mismatchingMagicCannotCreateRelation() {
    var relations = mock(CommonAttachmentReferenceAppService.class);
    var files = mock(FileStorageAppService.class);
    when(relations.list(anyString(), anyLong(), anyString())).thenReturn(List.of());
    var row = new FileUploadRecord();
    row.setContentType("image/png");
    when(files.requireOwned("fake.png")).thenReturn(row);
    when(files.open("fake.png"))
        .thenReturn(
            new ByteArrayInputStream("not png".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    var app =
        new ExampleAppService(
            mock(com.twinkle.example.service.ExampleService.class),
            mock(CodeReferenceAppService.class),
            mock(com.twinkle.activiti.appservice.WorkflowAccessAppService.class),
            mock(com.twinkle.activiti.appservice.IProcessAppService.class),
            mock(com.twinkle.activiti.appservice.WorkflowRoleAppService.class),
            relations,
            files,
            mock(com.twinkle.todoremind.appservice.TodoRemindAppService.class),
            mock(org.springframework.transaction.PlatformTransactionManager.class));
    assertThrows(ServiceException.class, () -> app.replaceQualifications(1L, List.of("fake.png")));
    verify(relations, never()).replace(anyString(), anyLong(), anyString(), anyList());
  }
}
