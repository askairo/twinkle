package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.activiti.appservice.*;
import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO;
import com.twinkle.activiti.service.IWorkflowService;
import com.twinkle.activiti.service.MultiApprovalService;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import java.util.stream.Stream;
import org.activiti.engine.task.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

/**
 * Registered policies and hooks use persisted workflow identity, not database-equivalent request
 * aliases.
 */
class WorkflowCanonicalModelBoundaryTest {
  /**
   * @return synthetic stored workflow identity
   */
  private Workflow workflow() {
    var row = new Workflow();
    row.setBizModel("fixture_record");
    row.setBizId(7L);
    row.setApplicantId(100L);
    row.setProcInstId("fixture-process");
    return row;
  }

  /**
   * Request aliases must not skip the policy attached to the actual persisted model, even for its
   * applicant.
   */
  @Test
  void requestAliasCannotBypassRegisteredReadPolicy() {
    var service = mock(IWorkflowService.class);
    when(service.getOne("FIXTURE_RECORD ", 7L)).thenReturn(workflow());
    var policy = mock(WorkflowReadPolicy.class);
    when(policy.model()).thenReturn("fixture_record");
    when(policy.canRead(7L)).thenReturn(false);
    @SuppressWarnings("unchecked")
    var provider = (ObjectProvider<WorkflowReadPolicy>) mock(ObjectProvider.class);
    when(provider.orderedStream()).thenAnswer(ignored -> Stream.of(policy));
    try (var security = mockStatic(SecurityUtils.class)) {
      security.when(SecurityUtils::getUserId).thenReturn(100L);
      var failure =
          assertThrows(
              ServiceException.class,
              () ->
                  new WorkflowAccessAppService(service, provider)
                      .requireReadable("FIXTURE_RECORD ", 7L));
      assertEquals(403, failure.getCode());
      verify(policy).canRead(7L);
    }
  }

  /**
   * Approved decisions always dispatch through the registered stored business model, never the
   * fallback for an alias.
   */
  @Test
  void approvalDispatchUsesStoredModel() {
    var service = mock(IWorkflowService.class);
    var access = mock(WorkflowAccessAppService.class);
    var queries = mock(IProcessQueryAppService.class);
    var factory = mock(WorkflowServiceFactory.class);
    var multi = mock(MultiApprovalService.class);
    var task = mock(Task.class);
    when(task.getProcessInstanceId()).thenReturn("fixture-process");
    var handler = mock(WorkflowService.class);
    when(factory.getService("fixture_record")).thenReturn(handler);
    when(service.lockApproval("FIXTURE_RECORD ", 7L)).thenReturn(9L);
    when(access.requireReadable("FIXTURE_RECORD ", 7L)).thenReturn(workflow());
    when(access.requireTask(anyString(), eq(7L), eq("fixture-task"))).thenReturn(task);
    var dto = new ApprovalInfo2DTO();
    dto.setBizModel("FIXTURE_RECORD ");
    dto.setBizId(7L);
    dto.setTaskId("fixture-task");
    dto.setState(1);
    new WorkflowEntryAppService(access, queries, factory, service, multi).approval(dto);
    assertEquals("fixture_record", dto.getBizModel());
    verify(factory).getService("fixture_record");
    verify(handler).approval(dto);
    verify(access).requireTask("fixture_record", 7L, "fixture-task");
  }

  /**
   * Invalidation and history writing also retain the same canonical dispatch rather than weakening
   * the business hooks.
   */
  @Test
  void invalidationAndSupplementDispatchUseStoredModel() {
    var service = mock(IWorkflowService.class);
    var access = mock(WorkflowAccessAppService.class);
    var factory = mock(WorkflowServiceFactory.class);
    var handler = mock(WorkflowService.class);
    when(factory.getService("fixture_record")).thenReturn(handler);
    when(access.requireReadable("FIXTURE_RECORD ", 7L)).thenReturn(workflow());
    var entry =
        new WorkflowEntryAppService(
            access,
            mock(IProcessQueryAppService.class),
            factory,
            service,
            mock(MultiApprovalService.class));
    try (var security = mockStatic(SecurityUtils.class)) {
      security.when(SecurityUtils::getUserId).thenReturn(100L);
      var invalid = new ApprovalInfo2DTO();
      invalid.setBizModel("FIXTURE_RECORD ");
      invalid.setBizId(7L);
      entry.invalid(invalid);
      assertEquals("fixture_record", invalid.getBizModel());
      verify(handler).invalid(invalid);
      var record = new WorkflowApprovalRecordDTO();
      record.setBizModel("FIXTURE_RECORD ");
      record.setBizId(7L);
      entry.supplement(record);
      assertEquals("fixture_record", record.getBizModel());
      verify(handler).supplement(record);
    }
  }
}
