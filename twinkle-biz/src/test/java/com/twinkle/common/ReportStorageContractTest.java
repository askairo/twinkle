package com.twinkle.common;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.twinkle.bizexample.domain.vo.BizExampleExportRow;
import com.twinkle.common.appservice.EasyExcelAppService;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.PageHelperUtils;
import com.twinkle.system.appservice.*;
import com.twinkle.system.domain.FileUploadRecord;
import com.twinkle.system.service.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.*;
import java.util.stream.Stream;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class ReportStorageContractTest {
  /** Clear fixture thread identity. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  /** Zero results still create an actual sheet with all11 explicit column headers. */
  @Test
  void emptyReportHasHeadersAndUsesGenericUpload() throws Exception {
    var transfer = mock(FileTransferAppService.class);
    var bytes = new AtomicReference<byte[]>();
    var input = new AtomicReference<InputStream>();
    when(transfer.upload(any(InputStream.class), eq("fixture.xlsx")))
        .thenAnswer(
            call -> {
              input.set(call.getArgument(0));
              bytes.set(input.get().readAllBytes());
              return "fixture.xlsx";
            });
    try (var pages = mockStatic(PageHelperUtils.class)) {
      pages
          .when(
              () ->
                  PageHelperUtils.paginate(
                      any(java.util.function.Supplier.class), eq(1000), any(Function.class)))
          .thenReturn(0);
      assertEquals(
          "fixture.xlsx",
          new EasyExcelAppService(transfer)
              .exportAndUploadToOss(
                  "fixture.xlsx",
                  "Fixture",
                  List::<BizExampleExportRow>of,
                  1000,
                  BizExampleExportRow.class));
    }
    try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(bytes.get()))) {
      assertEquals(1, workbook.getNumberOfSheets());
      assertEquals(11, workbook.getSheetAt(0).getRow(0).getLastCellNum());
      assertEquals(0, workbook.getSheetAt(0).getLastRowNum());
    }
    assertThrows(IOException.class, () -> input.get().read());
    verify(transfer, never()).initMultipartUpload(anyString());
  }

  /** Upload failures propagate so the report tool can persist FAIL rather than a false success. */
  @Test
  void uploadFailureIsNotSwallowed() {
    var transfer = mock(FileTransferAppService.class);
    when(transfer.upload(any(InputStream.class), anyString()))
        .thenThrow(new IllegalStateException("synthetic"));
    try (var pages = mockStatic(PageHelperUtils.class)) {
      pages
          .when(
              () ->
                  PageHelperUtils.paginate(
                      any(java.util.function.Supplier.class), eq(1000), any(Function.class)))
          .thenReturn(0);
      assertThrows(
          IllegalStateException.class,
          () ->
              new EasyExcelAppService(transfer)
                  .exportAndUploadToOss(
                      "fixture.xlsx",
                      "Fixture",
                      List::<BizExampleExportRow>of,
                      1000,
                      BizExampleExportRow.class));
    }
  }

  /** Ordinary file endpoints consult report vetoes before owner/admin shortcuts. */
  @Test
  void protectedFileVetoPrecedesRootAndUploaderAccess() {
    var actor = new LoginUser();
    actor.setUserId(1L);
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(actor, null, List.of()));
    var policy = mock(BusinessFileReadPolicy.class);
    doThrow(new ServiceException("not the report owner", 403))
        .when(policy)
        .requireAccess("fixture.xlsx");
    ObjectProvider<BusinessFileReadPolicy> provider = mock(ObjectProvider.class);
    when(provider.orderedStream()).thenAnswer(call -> Stream.of(policy));
    var records = mock(IFileUploadRecordService.class);
    var metadata = new FileUploadRecord();
    metadata.setCreateBy("admin");
    when(records.selectFileUploadRecordByFileId("fixture.xlsx")).thenReturn(metadata);
    var manager = mock(IFileManager.class);
    var files = new FileStorageAppService(manager, records, provider);
    assertThrows(ServiceException.class, () -> files.open("fixture.xlsx"));
    assertThrows(ServiceException.class, () -> files.url("fixture.xlsx"));
    verifyNoInteractions(manager);
  }
}
